package be.linuxreco.recommendation.infrastructure.rest;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class UsageFormatterTest {

    // les phrases sont recopiees en dur : si deux notes sont echangees par
    // erreur dans level(), le test rougit
    @ParameterizedTest
    @CsvSource({
            "5, Spécialement pensée pour",
            "4, Bien adaptée pour",
            "3, Possible avec quelques réglages pour",
            "2, Utilisable sans être prévue pour",
            "1, Pas adaptée pour",
            "9, Pas adaptée pour"
    })
    @DisplayName("Chaque note de la grille a sa phrase")
    void everyWeightHasItsText(int weight, String expected) {
        assertThat(UsageFormatter.level(weight)).isEqualTo(expected);
    }

    // MUSIC n'existe pas au catalogue : il represente un usage ajoute en base
    // sans nom court. son code ne doit jamais arriver a l'ecran
    @ParameterizedTest
    @CsvSource({
            "OFFICE, bureautique",
            "GAMING, jeux vidéo",
            "CREATIVE, création multimédia",
            "DEVELOPMENT, programmation",
            "EDUCATION, usage scolaire",
            "MUSIC, un autre de vos usages"
    })
    @DisplayName("Chaque usage a un nom court, meme inconnu")
    void everyUseCaseHasAName(String code, String expected) {
        assertThat(UsageFormatter.name(code)).isEqualTo(expected);
    }

    // les notes de CachyOS avant V12, gardees expres : c'est la note 1 en
    // EDUCATION qui a revele l'erreur, et elle n'existe plus au catalogue
    private static final Map<String, Integer> CACHYOS = Map.of(
            "OFFICE", 4, "GAMING", 5, "CREATIVE", 4, "DEVELOPMENT", 4, "EDUCATION", 1);

    @Test
    @DisplayName("Un usage note 1 n'est jamais annonce comme adapte")
    void weakUseCaseIsNotPromised() {
        assertThat(UsageFormatter.toTexts(Set.of("OFFICE", "EDUCATION"), CACHYOS))
                .containsExactly("Bien adaptée pour : bureautique.", "Pas adaptée pour : usage scolaire.");
    }

    @Test
    @DisplayName("Deux usages de meme note partagent une phrase, par ordre alphabetique")
    void sameWeightSharesOneText() {
        assertThat(UsageFormatter.toTexts(Set.of("OFFICE", "CREATIVE"), CACHYOS))
                .containsExactly("Bien adaptée pour : bureautique, création multimédia.");
    }

    @Test
    @DisplayName("Un usage absent du catalogue ne promet rien")
    void unknownUseCaseIsNotPromised() {
        assertThat(UsageFormatter.toTexts(Set.of("MUSIC"), CACHYOS))
                .containsExactly("Pas adaptée pour : un autre de vos usages.");
    }

    @Test
    @DisplayName("Aucun usage coche, aucune phrase")
    void noUseCaseGivesNoText() {
        assertThat(UsageFormatter.toTexts(Set.of(), CACHYOS)).isEmpty();
    }

}