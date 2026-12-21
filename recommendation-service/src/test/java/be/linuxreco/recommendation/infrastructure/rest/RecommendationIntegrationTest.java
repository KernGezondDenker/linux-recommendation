package be.linuxreco.recommendation.infrastructure.rest;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.linuxreco.recommendation.domain.Reason;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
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
}
