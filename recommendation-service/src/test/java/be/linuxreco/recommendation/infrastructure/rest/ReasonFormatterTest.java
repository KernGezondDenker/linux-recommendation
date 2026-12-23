package be.linuxreco.recommendation.infrastructure.rest;

import static org.assertj.core.api.Assertions.assertThat;

import be.linuxreco.recommendation.domain.Reason;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

// @EnumSource rejoue le test pour CHAQUE constante de Reason : un motif
// ajoute plus tard est teste sans ecrire une ligne (LIGHTWEIGHT_WISH,
// us #170, l'a ete ainsi).
class ReasonFormatterTest {

    @ParameterizedTest
    @EnumSource(Reason.class)
    @DisplayName("Chaque motif a une phrase non vide")
    void everyReasonHasAText(Reason reason) {
        assertThat(ReasonFormatter.toText(reason)).isNotBlank();
    }

    @ParameterizedTest
    @EnumSource(Reason.class)
    @DisplayName("Aucun motif n'expose le bareme : ni chiffre, ni signe + ou - entre parentheses")
    void noReasonLeaksPoints(Reason reason) {
        String text = ReasonFormatter.toText(reason);
        assertThat(text).doesNotContainPattern("[0-9]")
        .doesNotContain("(+").doesNotContain("(-");
    }

    @Test
    @DisplayName("Deux motifs differents ont deux phrases differentes")
    void textsAreDistinct() {
        List<String> texts = Arrays.stream(Reason.values()).map(ReasonFormatter::toText).toList();
        assertThat(texts).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("toTexts garde l'ordre du moteur")
    void toTextsKeepsOrder() {
        List<Reason> input = List.of(Reason.DRIVERS_INCLUDED, Reason.USAGE_MATCH);
        assertThat(ReasonFormatter.toTexts(input, Set.of("OFFICE", "EDUCATION"),
                Map.of("OFFICE", 4, "EDUCATION", 1)))
        .containsExactly(
            ReasonFormatter.toText(Reason.DRIVERS_INCLUDED),
            "Bien adaptée pour : bureautique.",
            "Pas adaptée pour : usage scolaire."
        );
    }

    @Test
    @DisplayName("Une liste vide de motifs donne une liste vide de phrases")
    void emptyListStaysEmpty() {
        assertThat(ReasonFormatter.toTexts(List.of(), Set.of("OFFICE"), Map.of("OFFICE", 4))).isEmpty();
    }
}
