package be.linuxreco.catalog.infrastructure.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.linuxreco.catalog.application.UseCaseService;
import be.linuxreco.catalog.domain.model.UseCase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// @WebMvcTest ne charge QUE la couche web : pas de base, pas de
// docker, pas de contexte complet. le service est remplace par un
// double, donc ce test mesure le contrat http et rien d'autre
@WebMvcTest(UseCaseController.class)
class UseCaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UseCaseService service;

    @Test
    void la_route_renvoie_les_cas_d_usage_en_json() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new UseCase(1, "OFFICE", "Bureautique et navigation"),
                new UseCase(2, "GAMING", "Jeux video")));

        mockMvc.perform(get("/api/v1/use-cases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].code").value("OFFICE"))
                .andExpect(jsonPath("$[0].label").value("Bureautique et navigation"));
    }

    // le test qui VERROUILLE le choix du dto. le domaine porte un id,
    // le contrat ne doit pas l'exposer. si quelqu'un "simplifie" un
    // jour en renvoyant l'objet du domaine, c'est ce test qui tombe
    @Test
    void l_identifiant_de_la_base_n_est_pas_expose() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new UseCase(42, "OFFICE", "Bureautique et navigation")));

        mockMvc.perform(get("/api/v1/use-cases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").doesNotExist());
    }
}