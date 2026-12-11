package be.linuxreco.catalog.infrastructure.rest;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

// @RestControllerAdvice : une classe qui s'applique a TOUS les
// controleurs du service. quand l'un d'eux laisse echapper une
// exception, c'est ici qu'elle atterrit, et c'est ici qu'on decide
// ce que le client voit.
//
// sans ce fichier, c'est spring qui decide, avec son propre format
@RestControllerAdvice
public class GestionnaireErreurs {

    private static final Logger journal =
            LoggerFactory.getLogger(GestionnaireErreurs.class);

    // URL inconnue -> 404
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, String>> routeInconnue(NoResourceFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, "Cette route n'existe pas.");
    }

    // argument invalide -> 400. ici on PEUT renvoyer le message :
    // il parle de ce que le client a envoye, pas de notre interieur
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> argumentInvalide(IllegalArgumentException e) {
        String texte = e.getMessage() == null ? "Requete invalide." : e.getMessage();
        return reponse(HttpStatus.BAD_REQUEST, texte);
    }

    // tout le reste -> 500, avec un message NEUTRE.
    //
    // le detail part dans les journaux du serveur, ou nous seuls le
    // lisons. le renvoyer au client exposerait les noms de tables, les
    // chemins de fichiers, parfois des fragments de requete sql - c'est
    // exactement ce que le §7.2 demande d'eviter
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> erreurInattendue(Exception e) {
        journal.error("erreur inattendue", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne est survenue.");
    }

    private ResponseEntity<Map<String, String>> reponse(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(Map.of("message", message));
    }
}