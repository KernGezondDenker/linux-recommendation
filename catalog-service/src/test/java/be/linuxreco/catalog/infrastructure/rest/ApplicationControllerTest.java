package be.linuxreco.catalog.infrastructure.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.linuxreco.catalog.application.ApplicationService;
import be.linuxreco.catalog.domain.model.Application;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// seule la couche web est chargee : ni base, ni docker. le service est
// un double, donc ce test mesure le contrat http et rien d'autre
@WebMvcTest(ApplicationController.class)
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationService service;

    // l'id est verifie expres : sans lui, le client ne pourrait pas
    // demander /applications/{id}/alternatives
    @Test
    void la_route_renvoie_les_logiciels_en_json() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new Application(1L, "Microsoft Word", "Bureautique", Application.Availability.NONE),
                new Application(5L, "LibreOffice Writer", "Bureautique", Application.Availability.ALL_DISTROS)));

        mockMvc.perform(get("/api/v1/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Microsoft Word"))
                .andExpect(jsonPath("$[0].linuxAvailability").value("NONE"));
    }

    @Test
    void un_logiciel_connu_rend_ses_alternatives() throws Exception {
        when(service.findAlternatives(1L)).thenReturn(Optional.of(List.of(
                new Application(5L, "LibreOffice Writer", "Bureautique", Application.Availability.ALL_DISTROS))));

        mockMvc.perform(get("/api/v1/applications/1/alternatives"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("LibreOffice Writer"));
    }

    // logiciel connu, aucune alternative : une vraie reponse, donc 200
    @Test
    void un_logiciel_sans_alternative_rend_une_liste_vide() throws Exception {
        when(service.findAlternatives(10L)).thenReturn(Optional.of(List.of()));

        mockMvc.perform(get("/api/v1/applications/10/alternatives"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // sans le 404, une mauvaise adresse afficherait "aucune alternative",
    // une reponse fausse presentee comme vraie
    @Test
    void un_logiciel_inconnu_repond_404() throws Exception {
        when(service.findAlternatives(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/applications/999/alternatives"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("logiciel inconnu : 999"));
    }

    // spring refuse l'adresse avant d'appeler le service : pas de when ici
    @Test
    void un_identifiant_qui_n_est_pas_un_nombre_repond_400() throws Exception {
        mockMvc.perform(get("/api/v1/applications/hack/alternatives"))
                .andExpect(status().isBadRequest());
    }

}
