package be.linuxreco.recommendation.infrastructure.rest;

import be.linuxreco.recommendation.infrastructure.dxdiag.DetectedHardware;
import be.linuxreco.recommendation.infrastructure.dxdiag.DxDiagParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// la porte http du parseur DxDiag (us #78). comme RecommendationController,
// aucun calcul ici : on lit le texte, on delegue, on renvoie le resultat.
//
// RG-04 : le texte recu n'est ni stocke ni journalise. il n'apparait dans
// aucun message d'erreur, donc GestionnaireErreurs ne peut pas l'ecrire
@RestController
@RequestMapping("/api/v1/hardware")
public class HardwareController {

    // 64 Ko (cahier §7.2). aucune propriete de application.yml ne sait
    // faire cela : server.tomcat.max-http-form-post-size ne compte que les
    // formulaires html, pas le text/plain. nginx.conf applique la meme
    // limite devant ce service : changer l'une oblige a changer l'autre
    static final int MAX_REPORT_BYTES = 64 * 1024;

    // text/plain et pas json : un rapport EST du texte, rien a echapper.
    //
    // InputStream et pas @RequestBody String : avec String, spring lirait
    // TOUT le corps en memoire avant de nous laisser mesurer sa taille
    @PostMapping(path = "/parse-dxdiag", consumes = MediaType.TEXT_PLAIN_VALUE)
    public DetectedHardware parseDxDiag(InputStream body) throws IOException {

        // un octet de plus que la limite suffit a savoir qu'elle est
        // depassee. on ne se fie pas a l'en-tete Content-Length : il est
        // absent quand le corps arrive par morceaux (chunked)
        byte[] bytes = body.readNBytes(MAX_REPORT_BYTES + 1);
        if (bytes.length > MAX_REPORT_BYTES) {
            throw refusal(HttpStatus.CONTENT_TOO_LARGE, "Le rapport dépasse 64 Ko.");
        }

        DetectedHardware hardware = DxDiagParser.parse(new String(bytes, StandardCharsets.UTF_8));

        // 422 et pas 400 : la requete est bien formee, c'est son contenu
        // qui n'est pas un rapport DxDiag
        if (hardware.nothingFound()) {
            throw refusal(HttpStatus.UNPROCESSABLE_CONTENT,
                    "Aucune caractéristique reconnue dans ce texte.");
        }
        return hardware;
    }

    // traduit en ProblemDetail par la classe parente de GestionnaireErreurs
    private static ErrorResponseException refusal(HttpStatus status, String detail) {
        return new ErrorResponseException(
                status, ProblemDetail.forStatusAndDetail(status, detail), null);
    }
}
