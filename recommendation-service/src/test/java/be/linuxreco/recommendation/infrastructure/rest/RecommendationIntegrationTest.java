package be.linuxreco.recommendation.infrastructure.rest;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.linuxreco.recommendation.domain.Reason;
import be.linuxreco.recommendation.infrastructure.catalog.SessionRecorder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;

// test d'integration de la chaine http complete (#106) :
// requete -> RecommendationController -> CatalogClient -> ScoringEngine
// -> reponse json. catalog-service ne tourne pas : MockRestServiceServer
// intercepte l'appel de CatalogClient et repond a sa place.
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
class RecommendationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockRestServiceServer catalogue;

    // ces tests portent sur le classement : l'historisation, simulee,
    // n'envoie rien au faux catalogue
    @MockitoBean
    private SessionRecorder sessionRecorder;

    @Test
    void une_distribution_trop_gourmande_est_ecartee_du_classement() throws Exception {
        // 1. PREPARER : deux distributions identiques sauf la RAM minimale
        String distributions = """
            [
              {"id":1, "name":"Legere", "minRamMb":1024, "recommendedRamMb":null,
               "minStorageGb":10, "minCpuMhz":null, "minCpuCores":null,
               "difficultyLevel":1, "shipsProprietaryDrivers":true,
               "supports32bit":false, "useCaseWeights":{"OFFICE":4}},
              {"id":2, "name":"Gourmande", "minRamMb":16384, "recommendedRamMb":null,
               "minStorageGb":10, "minCpuMhz":null, "minCpuCores":null,
               "difficultyLevel":1, "shipsProprietaryDrivers":true,
               "supports32bit":false, "useCaseWeights":{"OFFICE":4}}
            ]
            """;
            
        // #122 : ReasonFormatter est branche, le json porte des phrases et pas des noms de constantes
        // un pc de 8 Go : assez pour Legere, pas pour Gourmande
        String profil = """
            {"ramMb":8192, "storageGb":256, "cpuMhz":2400, "cpuCores":4,
             "is32bitOnly":false, "hasProprietaryGpu":true, "skillLevel":2,
             "selectedUseCases":["OFFICE"]}
            """;

        catalogue.expect(requestTo("http://localhost:8081/api/v1/distributions"))
                 .andRespond(withSuccess(distributions, MediaType.APPLICATION_JSON));

        // 2. AGIR et 3. VERIFIER
        mockMvc.perform(post("/api/v1/recommendations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profil))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.fallbackApplied").value(false))
               .andExpect(jsonPath("$.results.length()").value(1))
               .andExpect(jsonPath("$.results[0].name").value("Legere"))
               .andExpect(jsonPath("$.results[0].reasons").isArray())
               .andExpect(jsonPath("$.results[0].reasons", hasItem(ReasonFormatter.toText(Reason.USAGE_MATCH))))
               .andExpect(jsonPath("$.results[0].reasons", not(hasItem("USAGE_MATCH"))));

        // le faux catalogue a bien ete appele, une fois
        catalogue.verify();
    }

    // us #170 : deux distributions identiques, sauf le fait de legerete.
    // la cle isLightweight est celle que catalog-service publie (#174)
    private static final String LEGERE_ET_STANDARD = """
        [
          {"id":1, "name":"Standard", "minRamMb":1024, "recommendedRamMb":null,
           "minStorageGb":10, "minCpuMhz":null, "minCpuCores":null,
           "difficultyLevel":1, "shipsProprietaryDrivers":true,
           "supports32bit":false, "isLightweight":false,
           "useCaseWeights":{"OFFICE":4}},
          {"id":6, "name":"Legere", "minRamMb":1024, "recommendedRamMb":null,
           "minStorageGb":10, "minCpuMhz":null, "minCpuCores":null,
           "difficultyLevel":1, "shipsProprietaryDrivers":true,
           "supports32bit":false, "isLightweight":true,
           "useCaseWeights":{"OFFICE":4}}
        ]
        """;

    @Test
    void sans_prefersLightweight_la_requete_d_avant_marche_et_aucun_bonus_n_est_donne() throws Exception {
        // le profil d'avant la us #170, mot pour mot : AUCUNE cle
        // prefersLightweight. le champ doit etre facultatif (critere 3)
        String profilSansLaCle = """
            {"ramMb":8192, "storageGb":256, "cpuMhz":2400, "cpuCores":4,
             "is32bitOnly":false, "hasProprietaryGpu":true, "skillLevel":2,
             "selectedUseCases":["OFFICE"]}
            """;

        catalogue.expect(requestTo("http://localhost:8081/api/v1/distributions"))
                 .andRespond(withSuccess(LEGERE_ET_STANDARD, MediaType.APPLICATION_JSON));

        // usage OFFICE 4 -> +30 ; competence |1-2| -> -10 ; confort non
        // publie -> 0 ; pilotes fournis, debutant -> +10. brut 30 pour
        // les deux -> (30+55)/125 x 100 = 68 : la legerete n'a rien ajoute
        mockMvc.perform(post("/api/v1/recommendations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilSansLaCle))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.results.length()").value(2))
               .andExpect(jsonPath("$.results[0].score").value(68))
               .andExpect(jsonPath("$.results[1].score").value(68))
               .andExpect(jsonPath("$.results[*].reasons[*]",
                       not(hasItem(ReasonFormatter.toText(Reason.LIGHTWEIGHT_WISH)))));

        catalogue.verify();
    }

    @Test
    void avec_prefersLightweight_la_distribution_legere_passe_devant_avec_son_motif() throws Exception {
        String profilAvecLaCase = """
            {"ramMb":8192, "storageGb":256, "cpuMhz":2400, "cpuCores":4,
             "is32bitOnly":false, "hasProprietaryGpu":true, "skillLevel":2,
             "selectedUseCases":["OFFICE"], "prefersLightweight":true}
            """;

        catalogue.expect(requestTo("http://localhost:8081/api/v1/distributions"))
                 .andRespond(withSuccess(LEGERE_ET_STANDARD, MediaType.APPLICATION_JSON));

        // Legere : brut 30 + 10 = 40 -> (40+55)/125 x 100 = 76
        // Standard : inchangee, 68, et SANS le motif
        mockMvc.perform(post("/api/v1/recommendations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilAvecLaCase))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.results[0].name").value("Legere"))
               .andExpect(jsonPath("$.results[0].score").value(76))
               .andExpect(jsonPath("$.results[0].reasons",
                       hasItem(ReasonFormatter.toText(Reason.LIGHTWEIGHT_WISH))))
               .andExpect(jsonPath("$.results[1].name").value("Standard"))
               .andExpect(jsonPath("$.results[1].score").value(68))
               .andExpect(jsonPath("$.results[1].reasons",
                       not(hasItem(ReasonFormatter.toText(Reason.LIGHTWEIGHT_WISH)))));

        catalogue.verify();
    }
}
