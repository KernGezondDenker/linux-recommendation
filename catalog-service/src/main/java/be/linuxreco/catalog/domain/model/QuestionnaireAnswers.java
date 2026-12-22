package be.linuxreco.catalog.domain.model;

import java.util.Set;

/**
 * les reponses d'un visiteur au questionnaire, sans rien qui
 * l'identifie (RG-05).
 *
 * une liste FERMEE de champs, et non une Map qui accepterait tout : un
 * nom ou une adresse n'a ici aucun champ ou se loger. ajouter une
 * question demande d'ajouter un champ, mais aucune migration sql,
 * puisque la colonne answers est en JSON (§6.2).
 *
 * les noms sont ceux du corps de POST /api/v1/recommendations.
 */
public record QuestionnaireAnswers(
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

    public QuestionnaireAnswers {
        // copie defensive, comme useCaseWeights dans Distribution
        selectedUseCases = Set.copyOf(selectedUseCases);
    }
}
