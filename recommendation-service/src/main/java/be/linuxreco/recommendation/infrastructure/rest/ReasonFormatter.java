package be.linuxreco.recommendation.infrastructure.rest;

import be.linuxreco.recommendation.domain.Reason;
import java.util.List;

// traduit les motifs du moteur en phrases pour un visiteur sans
// vocabulaire technique (cahier §1.4, tache #122).
//
// le contrat de l'api NE CHANGE PAS : Item.reasons reste une List<String>.
// le front affiche toujours ce que le serveur envoie (le commentaire RG-03
// de App.jsx reste vrai), il n'a rien a modifier pour les motifs.
//
// regles d'ecriture des phrases (a appliquer a chaque texte) :
//   - aucun nombre, aucun point, aucun signe + ou - : le bareme est
//     interne, il ne veut rien dire pour l'utilisateur
//   - francais accentue, phrase complete commencant par une majuscule
//   - parler de SA situation (« votre machine », « votre carte graphique »)
//   - pas de jargon : ni « pilote proprietaire », ni « RAM », ni « distribution »
//     si un mot plus simple existe
final class ReasonFormatter {

    private ReasonFormatter() {
    }

    static String toText(Reason reason) {
        return switch (reason) {
            case USAGE_MATCH      -> "Convient aux usages que vous avez choisis.";
            case SKILL_MATCH      -> "Correspond à votre aisance avec l'informatique.";
            case SKILL_HARDER     -> "Demande plus d'aisance que le niveau que vous avez indiqué.";
            case SKILL_EASIER     -> "Plus simple que ce que votre niveau vous permet.";
            case HARDWARE_COMFORT -> "Votre ordinateur la fera fonctionner confortablement.";
            case DRIVERS_INCLUDED -> "Votre carte graphique NVIDIA fonctionnera dès l'installation.";
            case DRIVERS_MANUAL   -> "Votre carte graphique NVIDIA demandera une étape supplémentaire après l'installation.";
            case LIGHTWEIGHT_WISH -> "Un système léger et réactif, comme vous l'avez demandé.";
        };
    }

    static List<String> toTexts(List<Reason> reasons) {
        return reasons.stream().map(ReasonFormatter::toText).toList();
    }
}
