package be.linuxreco.catalog.infrastructure.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// le gestionnaire d'erreurs du service (#39).
//
// il ETEND ResponseEntityExceptionHandler, qui sait deja traduire
// toutes les exceptions de spring mvc avec le bon code : 404 pour une
// route inconnue, 405 pour une methode non autorisee, 400 pour un
// json mal forme ou un @Valid en echec.
//
// sans cet heritage, l'attrape-tout ci-dessous les avalait toutes et
// repondait 500 a leur place. c'est le bug corrige ici.
//
// format de sortie : le ProblemDetail de la RFC 9457, celui que spring
// produit nativement. un seul format pour toute l'api
@RestControllerAdvice
public class GestionnaireErreurs extends ResponseEntityExceptionHandler {

    private static final Logger journal =
            LoggerFactory.getLogger(GestionnaireErreurs.class);

    // PAS de handler pour IllegalArgumentException, et c'est voulu.
    //
    // dans ce service, ces exceptions viennent des invariants du
    // domaine (Distribution.java, Application.java...), donc d'une
    // donnee incoherente EN BASE. c'est une faute serveur, pas une
    // faute du client : un 400 accuserait l'utilisateur d'un probleme
    // qui est le notre. elles tombent dans l'attrape-tout et
    // ressortent en 500, ce qui est correct.
    //
    // le jour ou une route du catalogue acceptera une entree du
    // client, c'est @Valid qui s'en chargera, et la classe parente la
    // traduira en 400.

    // tout ce que la classe parente ne traite pas -> 500.
    //
    // Exception.class est le match le MOINS specifique : spring
    // choisit toujours le handler le plus proche dans la hierarchie,
    // donc les exceptions de spring mvc continuent de partir chez le
    // parent. c'est ce qui permet aux deux de coexister.
    //
    // le detail renvoye est NEUTRE. la trace complete va dans les
    // journaux du serveur : la renvoyer au client exposerait les noms
    // de tables, les chemins de fichiers, parfois des fragments de
    // requete sql (cahier §7.2)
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