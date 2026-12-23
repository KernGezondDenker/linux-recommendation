package be.linuxreco.recommendation.infrastructure.rest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.linuxreco.recommendation.infrastructure.catalog.CatalogClient;
import be.linuxreco.recommendation.infrastructure.catalog.SessionRecorder;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// les parades du cahier §7.2 que ce service porte, verifiees a travers
// http (#146) : validation des entrees, messages d'erreur, CORS.
// docs/securite.md cite ces tests comme preuves.
//
// CatalogClient est simule : "le catalogue n'est pas appele" prouve que
// la requete est refusee AVANT tout traitement metier
@WebMvcTest(RecommendationController.class)
class SecuriteHttpTest {

    private static final String ROUTE = "/api/v1/recommendations";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogClient catalogClient;

    // simule aussi : @WebMvcTest ne charge pas les @Component
    @MockitoBean
    private SessionRecorder sessionRecorder;

    // un profil valide, dont on remplace UN champ a la fois
    private static String profil(String champ, String valeur) {
        String valide = """
            {"ramMb":8192, "storageGb":256, "cpuMhz":2400, "cpuCores":4,
             "is32bitOnly":false, "hasProprietaryGpu":true, "skillLevel":2,
             "selectedUseCases":["OFFICE"]}
            """;
        return valide.replaceFirst(
                "\"" + champ + "\":(\\[.*?\\]|\\w+)", "\"" + champ + "\":" + valeur);
    }

    private static String usages(int nombre) {
        return IntStream.range(0, nombre)
                .mapToObj(i -> "\"U" + i + "\"")
                .collect(Collectors.joining(",", "[", "]"));
    }

    // --- valeurs d'entree aberrantes ---

    // chaque borne @Min / @Max, un cran trop loin
    @ParameterizedTest
    @CsvSource({
            "ramMb, 127", "ramMb, 1048577",
            "storageGb, 0", "storageGb, 1048577",
            "cpuMhz, 0", "cpuMhz, 100001",
            "cpuCores, 0", "cpuCores, 257",
            "skillLevel, 0", "skillLevel, 6"
    })
    void une_valeur_hors_bornes_est_refusee_avant_tout_traitement(String champ, String valeur)
            throws Exception {
        verifierRefus(profil(champ, valeur));
    }

    // regression : ce cas repondait 500 avant la #146
    @Test
    void un_usage_null_est_refuse() throws Exception {
        verifierRefus(profil("selectedUseCases", "[null]"));
    }

    @Test
    void une_liste_d_usages_demesuree_est_refusee() throws Exception {
        verifierRefus(profil("selectedUseCases", usages(51)));
    }

    @Test
    void un_code_d_usage_trop_long_est_refuse() throws Exception {
        verifierRefus(profil("selectedUseCases", "[\"" + "X".repeat(31) + "\"]"));
    }

    @Test
    void un_json_mal_forme_est_refuse() throws Exception {
        verifierRefus("{\"ramMb\":");
    }

    // le pendant des refus : les bornes n'excluent aucun usage legitime
    @Test
    void les_valeurs_aux_limites_des_usages_sont_acceptees() throws Exception {
        when(catalogClient.fetchAll()).thenReturn(List.of());

        mockMvc.perform(post(ROUTE).contentType(MediaType.APPLICATION_JSON)
                        .content(profil("selectedUseCases", usages(50))))
                .andExpect(status().isOk());
        mockMvc.perform(post(ROUTE).contentType(MediaType.APPLICATION_JSON)
                        .content(profil("selectedUseCases", "[\"" + "X".repeat(30) + "\"]")))
                .andExpect(status().isOk());
    }

    private void verifierRefus(String corps) throws Exception {
        mockMvc.perform(post(ROUTE).contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(catalogClient);
    }

    // --- divulgation par messages d'erreur ---

    // l'exception reelle quand catalog-service est arrete : son message
    // porte l'adresse interne du service
    @Test
    void une_erreur_interne_ne_divulgue_pas_son_message() throws Exception {
        when(catalogClient.fetchAll()).thenThrow(new RuntimeException(
                "I/O error on GET request for \"http://catalog-service:8081/api/v1/distributions\""));

        mockMvc.perform(post(ROUTE).contentType(MediaType.APPLICATION_JSON)
                        .content(profil("ramMb", "8192")))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Une erreur interne est survenue."))
                .andExpect(content().string(not(containsString("catalog-service"))));
    }

    // l'attrape-tout ne doit pas avaler les erreurs de spring mvc
    @Test
    void une_methode_non_autorisee_renvoie_405() throws Exception {
        mockMvc.perform(get(ROUTE)).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void une_route_inconnue_renvoie_404() throws Exception {
        mockMvc.perform(get("/api/v1/nimportequoi")).andExpect(status().isNotFound());
    }

    // --- requetes inter-origines ---

    // l'origine autorisee est la valeur par defaut de application.yml
    @Test
    void seule_l_origine_du_front_est_autorisee() throws Exception {
        mockMvc.perform(options(ROUTE)
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mockMvc.perform(options(ROUTE)
                        .header("Origin", "http://site-malveillant.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
