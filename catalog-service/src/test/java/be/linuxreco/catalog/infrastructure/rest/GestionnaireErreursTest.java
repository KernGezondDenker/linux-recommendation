package be.linuxreco.catalog.infrastructure.rest;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class GestionnaireErreursTest {

    private final GestionnaireErreurs gestionnaire = new GestionnaireErreurs();

    // le test qui verifie la PROPRIETE DE SECURITE : le message
    // interne ne doit jamais arriver jusqu'au client
    @Test
    void une_erreur_interne_ne_divulgue_pas_son_message() {
        var reponse = gestionnaire.erreurInattendue(
                new RuntimeException("Table 'distribution' doesn't exist"));

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(reponse.getBody().get("message"))
                .isEqualTo("Une erreur interne est survenue.")
                .doesNotContain("distribution");
    }

    @Test
    void un_argument_invalide_renvoie_400_et_son_message() {
        var reponse = gestionnaire.argumentInvalide(
                new IllegalArgumentException("la difficulte doit etre entre 1 et 5"));

        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(reponse.getBody().get("message"))
                .isEqualTo("la difficulte doit etre entre 1 et 5");
    }
}