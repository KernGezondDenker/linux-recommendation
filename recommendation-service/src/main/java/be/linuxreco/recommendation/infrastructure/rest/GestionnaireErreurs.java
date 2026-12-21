package be.linuxreco.recommendation.infrastructure.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// le gestionnaire d'erreurs du service, jumeau de celui de
// catalog-service (#39). la revue de securite (#146) a montre que la
// parade du cahier §7.2 n'existait que la-bas.
//
// recopie et non partage : les deux services se construisent et se
// deploient separement, une bibliotheque commune les lierait pour une
// seule methode.
//
// la classe parente traduit deja les exceptions de spring mvc au format
// ProblemDetail (RFC 9457) : 400 pour un @Valid en echec ou un json mal
// forme, 404, 405... le front ne lit que le code http, il ne change pas
@RestControllerAdvice
public class GestionnaireErreurs extends ResponseEntityExceptionHandler {

    private static final Logger journal =
            LoggerFactory.getLogger(GestionnaireErreurs.class);

    // tout le reste -> 500, avec un detail NEUTRE. cas typique ici :
    // catalog-service injoignable. le message de l'exception contient
    // alors l'adresse interne http://catalog-service:8081, qui ne doit
    // aller que dans les journaux du serveur
    @ExceptionHandler(Exception.class)
    public ProblemDetail erreurInattendue(Exception e) {
        journal.error("erreur inattendue", e);

        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne est survenue.");
        probleme.setTitle("Internal Server Error");
        return probleme;
    }
}
