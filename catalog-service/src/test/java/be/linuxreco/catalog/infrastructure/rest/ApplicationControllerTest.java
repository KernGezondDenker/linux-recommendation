package be.linuxreco.catalog.infrastructure.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.linuxreco.catalog.application.ApplicationService;
import be.linuxreco.catalog.domain.model.Application;
import java.util.List;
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
}
