package be.linuxreco.recommendation.infrastructure.dxdiag;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

// les fichiers exemple-*.txt sont SYNTHETIQUES (voir dxdiag/LISEZMOI.md) :
// ecrits a la main sur le modele de vrais rapports. les rapports reels
// anonymises sont l'objet de la tache #81
class DxDiagParserTest {

    private static DetectedHardware parseFile(String name) throws IOException {
        try (InputStream in = DxDiagParserTest.class.getResourceAsStream("/dxdiag/" + name)) {
            return DxDiagParser.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    // --- rapports complets ---

    @Test
    @DisplayName("Portable intel + nvidia : seconde carte vue, disque D: ignore, coeurs a verifier")
    void intelLaptopWithNvidia() throws IOException {
        assertThat(parseFile("exemple-portable-intel-nvidia.txt")).isEqualTo(
                new DetectedHardware(16384, 475, 2300, 20, true, false, true));
    }

    @Test
    @DisplayName("Fixe amd, windows en francais : vrais coeurs lus dans le nom, pas de nvidia")
    void frenchAmdDesktop() throws IOException {
        assertThat(parseFile("exemple-fixe-amd-francais.txt")).isEqualTo(
                new DetectedHardware(8192, 232, 3600, 6, false, false, false));
    }

    @Test
    @DisplayName("Windows 32 bits et pilote generique : ni l'architecture ni la carte ne sont affirmees")
    void old32bitMachine() throws IOException {
        assertThat(parseFile("exemple-ancien-32-bits.txt")).isEqualTo(
                new DetectedHardware(1024, 74, 800, 2, true, null, null));
    }

    // --- valeurs une par une ---

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Exemple (8 CPUs), ~2.0GHz  | 2000",
            "Exemple (8 CPUs), ~2,3GHz  | 2300",
            "Exemple (1 CPU), ~800MHz   | 800",
            "Exemple, ~3.0GHz           | 3000",
            "Exemple @ 3.10GHz (4 CPUs) | "
    })
    @DisplayName("Frequence : le nombre apres ~, en MHz")
    void frequency(String processor, Integer expected) {
        assertThat(DxDiagParser.parse("Processor: " + processor).cpuMhz()).isEqualTo(expected);
    }

    @Test
    @DisplayName("Sans nombre de processeurs, le nombre de coeurs reste inconnu")
    void unknownCores() {
        DetectedHardware hw = DxDiagParser.parse("Processor: Exemple, ~3.0GHz");
        assertThat(hw.cpuCores()).isNull();
        assertThat(hw.cpuCoresAreLogical()).isFalse();
    }

    @Test
    @DisplayName("Une seule carte non nvidia suffit a repondre non")
    void nonNvidiaCard() {
        assertThat(DxDiagParser.parse("Card name: AMD Radeon RX 580").hasProprietaryGpu()).isFalse();
    }

    @Test
    @DisplayName("Les fins de ligne windows sont acceptees")
    void windowsLineEndings() {
        DetectedHardware hw = DxDiagParser.parse(
                "Memory: 8192MB RAM\r\nDrive: C:\r\nTotal Space: 100.9 GB\r\n");
        assertThat(hw.ramMb()).isEqualTo(8192);
        assertThat(hw.storageGb()).isEqualTo(100);
    }

    @Test
    @DisplayName("La taille d'un autre disque n'est jamais prise pour celle de C:")
    void otherDriveIsNotC() {
        assertThat(DxDiagParser.parse("Drive: D:\nTotal Space: 931.5 GB").storageGb()).isNull();
        // C: sans taille, suivi de D: : la taille de D: ne doit pas deborder
        assertThat(DxDiagParser.parse("Drive: C:\nDrive: D:\nTotal Space: 931.5 GB").storageGb()).isNull();
    }

    // --- textes inattendus ---

    @ParameterizedTest
    @ValueSource(strings = {
            "", "\n\n", ":", "bonjour", "Memory:", "Memory: beaucoup",
            // plus grand qu'un int : ignore, pas d'exception
            "Memory: 99999999999999999999MB RAM", "Processor: ~", "Drive: C:\nTotal Space: plein"
    })
    @DisplayName("Un texte qui n'est pas un rapport ne donne rien, sans exception")
    void garbageGivesNothing(String text) {
        assertThat(DxDiagParser.parse(text).nothingFound()).isTrue();
    }

    @Test
    @DisplayName("Un rapport partiel n'est pas vide : ce qui est lu est garde")
    void partialReport() {
        DetectedHardware hw = DxDiagParser.parse("Memory: 4096MB RAM");
        assertThat(hw.nothingFound()).isFalse();
        assertThat(hw.ramMb()).isEqualTo(4096);
        assertThat(hw.cpuMhz()).isNull();
    }
}
