package be.linuxreco.catalog.infrastructure.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.linuxreco.catalog.application.SessionService;
import be.linuxreco.catalog.application.UnknownDistributionException;
import be.linuxreco.catalog.domain.model.QuestionnaireAnswers;
import be.linuxreco.catalog.domain.model.RecommendationSession;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// le contrat http de la route, service simule : codes de reponse, forme
// du json et validation des entrees
@WebMvcTest(SessionController.class)
class SessionControllerTest {

    private static final String VALIDE = """
        {"answers":{"ramMb":8192, "storageGb":256, "cpuMhz":2400, "cpuCores":4,
          "is32bitOnly":false, "hasProprietaryGpu":true, "skillLevel":2,
          "selectedUseCases":["OFFICE"], "prefersLightweight":true},
         "recommendedDistributionId":1}
        """;

    private static final QuestionnaireAnswers REPONSES =
            new QuestionnaireAnswers(8192, 256, 2400, 4, false, true, 2, Set.of("OFFICE"), true);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SessionService service;

    private ResultActions envoyer(String corps) throws Exception {
        return mockMvc.perform(post("/api/v1/sessions")
                .contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    @Test
    void une_session_valide_repond_201_avec_son_identifiant_et_sa_date() throws Exception {
        UUID id = UUID.fromString("6f1f7a52-3c0e-4d0b-9a53-0d7c1f0a2b11");
        when(service.save(REPONSES, 1L)).thenReturn(new RecommendationSession(
                id, Instant.parse("2026-12-22T20:00:00Z"), REPONSES, 1L));

        envoyer(VALIDE)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.createdAt").value("2026-12-22T20:00:00Z"));
    }

    // chaque borne un cran trop loin, comme SecuriteHttpTest dans
    // recommendation-service
    @ParameterizedTest
    @CsvSource({
            "ramMb, 127", "ramMb, 1048577",
            "storageGb, 0", "storageGb, 1048577",
            "cpuMhz, 0", "cpuMhz, 100001",
            "cpuCores, 0", "cpuCores, 257",
            "skillLevel, 0", "skillLevel, 6",
            "selectedUseCases, null", "selectedUseCases, [null]"
    })
    void une_reponse_hors_bornes_est_refusee(String champ, String valeur) throws Exception {
        envoyer(VALIDE.replaceFirst(
                "\"" + champ + "\":(\\[.*?\\]|\\w+)", "\"" + champ + "\":" + valeur))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void des_reponses_absentes_sont_refusees() throws Exception {
        envoyer("{\"recommendedDistributionId\":1}").andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    // RG-05 : un champ hors de la liste n'atteint meme pas le service
    @Test
    void un_champ_nominatif_ajoute_est_ignore() throws Exception {
        when(service.save(any(), any())).thenReturn(new RecommendationSession(
                UUID.randomUUID(), Instant.now(), REPONSES, 1L));

        envoyer(VALIDE.replace("\"ramMb\"", "\"nom\":\"Jean Dupont\", \"ramMb\""))
                .andExpect(status().isCreated());

        verify(service).save(REPONSES, 1L);
    }

    @Test
    void une_distribution_inconnue_repond_422() throws Exception {
        when(service.save(any(), eq(999L))).thenThrow(new UnknownDistributionException(999L));

        envoyer(VALIDE.replace("\"recommendedDistributionId\":1", "\"recommendedDistributionId\":999"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("distribution inconnue : 999"));
    }
}
