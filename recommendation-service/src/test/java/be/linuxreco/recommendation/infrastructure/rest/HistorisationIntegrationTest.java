package be.linuxreco.recommendation.infrastructure.rest;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.SocketTimeoutException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.test.web.servlet.MockMvc;

// l'historisation de bout en bout (#132) : la recommandation part-elle
// vers catalog-service, et survit-elle a son echec ? meme montage que
// RecommendationIntegrationTest, mais avec le vrai SessionRecorder
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
class HistorisationIntegrationTest {

    private static final String DISTRIBUTIONS = """
        [
          {"id":7, "name":"Premiere", "minRamMb":1024, "minStorageGb":10,
           "difficultyLevel":2, "shipsProprietaryDrivers":true,
           "supports32bit":false, "useCaseWeights":{"OFFICE":5}},
          {"id":3, "name":"Seconde", "minRamMb":1024, "minStorageGb":10,
           "difficultyLevel":2, "shipsProprietaryDrivers":true,
           "supports32bit":false, "useCaseWeights":{"OFFICE":1}}
        ]
        """;

    private static final String PROFIL = """
        {"ramMb":8192, "storageGb":256, "cpuMhz":2400, "cpuCores":4,
         "is32bitOnly":false, "hasProprietaryGpu":true, "skillLevel":2,
         "selectedUseCases":["OFFICE"], "prefersLightweight":true}
        """;

    // execute la tache tout de suite, sur le meme thread : l'envoi est
    // termine quand la reponse arrive, le test n'a rien a attendre.
    // SessionRecorderTest verifie, lui, que l'envoi est bien differe
    @TestConfiguration(proxyBeanMethods = false)
    static class EnvoiImmediat {
        @Bean
        TaskExecutor taskExecutor() {
            return new SyncTaskExecutor();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockRestServiceServer catalogue;

    // la comparaison du corps est STRICTE : rien d'autre que ces champs ne
    // quitte le service (RG-05). l'id 7 est celui de la premiere du
    // classement
    @Test
    void la_recommandation_est_envoyee_a_l_historique() throws Exception {
        attendreLeCatalogue();
        catalogue.expect(requestTo("http://localhost:8081/api/v1/sessions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("""
                    {"answers":{"ramMb":8192, "storageGb":256, "cpuMhz":2400, "cpuCores":4,
                      "is32bitOnly":false, "hasProprietaryGpu":true, "skillLevel":2,
                      "selectedUseCases":["OFFICE"], "prefersLightweight":true},
                     "recommendedDistributionId":7}
                    """, JsonCompareMode.STRICT))
                .andRespond(withStatus(HttpStatus.CREATED));

        verifierRecommandation();
    }

    @Test
    void un_refus_de_l_historique_laisse_passer_la_recommandation() throws Exception {
        verifierMalgre(withServerError());
    }

    @Test
    void un_historique_qui_ne_repond_pas_laisse_passer_la_recommandation() throws Exception {
        verifierMalgre(withException(new SocketTimeoutException("Read timed out")));
    }

    private void verifierMalgre(ResponseCreator echec) throws Exception {
        attendreLeCatalogue();
        catalogue.expect(requestTo("http://localhost:8081/api/v1/sessions")).andRespond(echec);

        verifierRecommandation();
    }

    private void attendreLeCatalogue() {
        catalogue.expect(requestTo("http://localhost:8081/api/v1/distributions"))
                .andRespond(withSuccess(DISTRIBUTIONS, MediaType.APPLICATION_JSON));
    }

    private void verifierRecommandation() throws Exception {
        mockMvc.perform(post("/api/v1/recommendations")
                        .contentType(MediaType.APPLICATION_JSON).content(PROFIL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results.length()").value(2))
                .andExpect(jsonPath("$.results[0].distributionId").value(7));

        // les deux appels ont bien eu lieu : le test ne passe pas parce
        // que l'historisation aurait ete oubliee
        catalogue.verify();
    }
}
