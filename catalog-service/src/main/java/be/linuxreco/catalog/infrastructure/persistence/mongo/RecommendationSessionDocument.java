package be.linuxreco.catalog.infrastructure.persistence.mongo;

import java.time.Instant;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// la forme DOCUMENT d'une session.
//
// la ou mysql range les reponses dans une colonne JSON, mongo les
// imbrique directement : un document EST deja du json. la date devient
// un type Date natif, toujours en UTC
@Document(collection = "recommendation_sessions")
public record RecommendationSessionDocument(

        // String et non UUID : meme texte de 36 caracteres que la colonne
        // CHAR(36), et aucun reglage d'encodage binaire a prevoir
        @Id String id,

        Instant createdAt,
        AnswersDocument answers,

        // aucune cle etrangere en mongo : SessionService verifie que la
        // distribution existe
        Long recommendedDistributionId
) {

    // recopie de QuestionnaireAnswers : le document ne depend pas du
    // domaine (regle 2 du §5.3)
    public record AnswersDocument(
            int ramMb,
            int storageGb,
            int cpuMhz,
            int cpuCores,
            boolean is32bitOnly,
            boolean hasProprietaryGpu,
            int skillLevel,
            Set<String> selectedUseCases,
            boolean prefersLightweight
    ) {
    }
}
