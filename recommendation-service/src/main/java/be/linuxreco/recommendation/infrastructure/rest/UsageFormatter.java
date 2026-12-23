package be.linuxreco.recommendation.infrastructure.rest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

// dit a quel point une distribution convient a chaque usage coche (#235).
//
// l'ancien motif, « Convient aux usages que vous avez choisis. », ne
// regardait que la moyenne : il s'affichait meme quand un des usages
// coches avait la note 1. ici, chaque usage est juge sur SA note.
//
// classe separee de ReasonFormatter : lui traduit une constante du moteur,
// celle-ci a besoin des notes de la distribution
final class UsageFormatter {

    // les bornes de la grille (§4.5)
    private static final int WEIGHT_MIN = 1;
    private static final int WEIGHT_MAX = 5;

    private UsageFormatter() {
    }

    // le debut de la phrase, selon la note de la grille (§4.5). aucun
    // chiffre dans le texte, comme dans ReasonFormatter : le bareme est interne.
    // default couvre la note 1 et toute note imprevue : dans le doute, on ne
    // promet rien au visiteur
    static String level(int weight) {
        return switch (weight) {
            case 5 -> "Spécialement pensée pour";
            case 4 -> "Bien adaptée pour";
            case 3 -> "Possible avec quelques réglages pour";
            case 2 -> "Utilisable sans être prévue pour";
            default -> "Pas adaptée pour";
        };
    }

    // le nom court d'un usage, pour tenir dans une phrase : le libelle du
    // catalogue, « Création multimédia (image, photo, vidéo) », serait trop long.
    //
    // un usage ajoute en base sans nom ici recoit une formule generale. on
    // n'affiche jamais le code lui-meme : il ne dit rien au visiteur, et il
    // vient de la requete, donc on ne lui fait pas confiance
    static String name(String code) {
        return switch (code) {
            case "OFFICE" -> "bureautique";
            case "GAMING" -> "jeux vidéo";
            case "CREATIVE" -> "création multimédia";
            case "DEVELOPMENT" -> "programmation";
            case "EDUCATION" -> "usage scolaire";
            default -> "un autre de vos usages";
        };
    }

    // une phrase par note, de la meilleure a la moins bonne. les usages de
    // meme note partagent leur phrase, pour ne pas allonger la liste.
    //
    // sorted() : un Set n'a pas d'ordre garanti, la meme demande pourrait
    // sinon donner deux phrases differentes d'un demarrage a l'autre.
    // distinct() : deux usages inconnus portent le meme nom.
    // un usage sans note vaut WEIGHT_MIN, comme dans ScoringEngine
    static List<String> toTexts(Set<String> selected, Map<String, Integer> weights) {
        List<String> texts = new ArrayList<>();
        for (int weight = WEIGHT_MAX; weight >= WEIGHT_MIN; weight--) {
            int current = weight;
            String names = selected.stream()
                    .filter(code -> weights.getOrDefault(code, WEIGHT_MIN) == current)
                    .map(code -> name(code))
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining(", "));
            if (!names.isEmpty()) {
                texts.add(level(weight) + " : " + names + ".");
            }
        }
        return texts;
    }

}