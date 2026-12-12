package be.linuxreco.catalog.infrastructure.rest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.linuxreco.catalog.application.UseCaseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// ces tests passent par le VRAI cycle http, donc ils prouvent que
// spring route bien les erreurs a travers le gestionnaire. les tests
// precedents appelaient ses methodes directement, ce qui ne prouvait
// rien sur le branchement - remarque de revue de Martin
@WebMvcTest(UseCaseController.class)
class GestionnaireErreursTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UseCaseService service;

    // la regression signalee en revue : avant ce correctif, un POST
    // sur une route en lecture seule repondait 500 au lieu de 405
    @Test
    void une_methode_non_autorisee_renvoie_405() throws Exception {
        mockMvc.perform(post("/api/v1/use-cases"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void une_route_inconnue_renvoie_404() throws Exception {
        mockMvc.perform(get("/api/v1/nimportequoi"))
                .andExpect(status().isNotFound());
    }

    // la PROPRIETE DE SECURITE, cette fois verifiee a travers http :
    // on fait echouer le service avec un message qui ressemble a une
    // vraie erreur mysql, et on exige qu'il n'en reste rien
    @Test
    void une_erreur_interne_ne_divulgue_pas_son_message() throws Exception {
        when(service.findAll())
                .thenThrow(new RuntimeException("Table 'use_case' doesn't exist"));

        mockMvc.perform(get("/api/v1/use-cases"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Une erreur interne est survenue."))
                .andExpect(content().string(not(containsString("use_case"))));
    }
}