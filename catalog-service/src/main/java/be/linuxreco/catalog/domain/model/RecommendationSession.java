package be.linuxreco.catalog.domain.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * la trace anonyme d'une recommandation (F7).
 *
 * "session" ne designe pas une session web : ni cookie, ni compte. deux
 * recommandations d'un meme visiteur donnent deux sessions que rien ne
 * relie entre elles.
 */
public record RecommendationSession(

        // CHAR(36) en base. un UUID et non un AUTO_INCREMENT : tire au
        // hasard, il ne revele ni l'ordre ni le nombre des sessions, et
        // il se genere sans la base, donc pareil en mysql et en mongo
        UUID id,

        // un Instant est un point dans le temps, sans fuseau horaire
        Instant createdAt,

        QuestionnaireAnswers answers,

        // la premiere du classement. null si le classement etait vide,
        // ou si la distribution a quitte le catalogue depuis (ON DELETE
        // SET NULL, §6.2)
        Long recommendedDistributionId

) {

    public RecommendationSession {
        if (id == null) {
            throw new IllegalArgumentException("l'identifiant est obligatoire");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("la date est obligatoire");
        }
        if (answers == null) {
            throw new IllegalArgumentException("les reponses sont obligatoires");
        }
    }

    /** une nouvelle session : c'est ici que naissent l'identifiant et la date. */
    public static RecommendationSession create(QuestionnaireAnswers answers,
                                               Long recommendedDistributionId) {
        return new RecommendationSession(
                UUID.randomUUID(),
                // a la seconde, comme la colonne DATETIME. sans cela, mysql
                // arrondirait et mongo garderait les millisecondes : la
                // meme session aurait deux dates selon la base
                Instant.now().truncatedTo(ChronoUnit.SECONDS),
                answers,
                recommendedDistributionId);
    }
}
