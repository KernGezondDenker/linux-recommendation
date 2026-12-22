package be.linuxreco.catalog.infrastructure.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.linuxreco.catalog.application.DistributionService;
import be.linuxreco.catalog.domain.model.Distribution;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DistributionController.class)
class DistributionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DistributionService service;

    private static Distribution unExemple() {
        return new Distribution(
                1L, "Linux Mint", "22", "une description", "https://linuxmint.com/", "Cinnamon",
                2048, 4096, 20, 1000, 2,
                1, true, true, true, Map.of("OFFICE", 5));
    }

    @Test
    void la_route_renvoie_les_distributions_en_json() throws Exception {
        when(service.findAll()).thenReturn(List.of(unExemple()));

        mockMvc.perform(get("/api/v1/distributions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Linux Mint"))
                .andExpect(jsonPath("$[0].useCaseWeights.OFFICE").value(5));
    }

    // le test qui protege le CONTRAT avec recommendation-service :
    // ces onze champs sont exactement ceux que lit CatalogClient.
    // en retirer un casserait le moteur, et aucun autre test ne le
    // verrait puisque rien ne teste le lien entre les deux services
    @Test
    void le_contrat_conserve_les_champs_attendus_par_le_moteur() throws Exception {
        when(service.findAll()).thenReturn(List.of(unExemple()));

        var resultat = mockMvc.perform(get("/api/v1/distributions"))
                .andExpect(status().isOk());

        for (String champ : List.of("id", "name", "minRamMb", "recommendedRamMb",
                "minStorageGb", "minCpuMhz", "minCpuCores", "difficultyLevel",
                "shipsProprietaryDrivers", "supports32bit", "useCaseWeights")) {
            resultat.andExpect(jsonPath("$[0]." + champ).exists());
        }
    }

    // #174 : le fait de legerete doit sortir de l'api SOUS CE NOM.
    // un record dont le composant commence par "is" est un piege
    // classique de jackson (il pourrait l'exposer en "lightweight") :
    // si ce nom changeait, recommendation-service (#175) lirait false
    // pour tout le monde, sans aucune erreur. on verifie donc la cle
    // exacte ET la valeur, pour ne pas confondre avec un false par defaut
    @Test
    void la_route_expose_is_lightweight_sous_son_nom() throws Exception {
        when(service.findAll()).thenReturn(List.of(unExemple()));

        mockMvc.perform(get("/api/v1/distributions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isLightweight").value(true))
                .andExpect(jsonPath("$[0].lightweight").doesNotExist());
    }

    // le lien doit sortir de l'api sous ce nom exact : la fiche du front
    // (F5) le lira. un autre nom donnerait undefined, sans aucune erreur
    @Test
    void la_route_expose_le_lien_officiel() throws Exception {
        when(service.findAll()).thenReturn(List.of(unExemple()));

        mockMvc.perform(get("/api/v1/distributions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].websiteUrl").value("https://linuxmint.com/"));
    }
}