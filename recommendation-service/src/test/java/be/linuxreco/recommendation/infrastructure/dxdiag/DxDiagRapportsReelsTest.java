package be.linuxreco.recommendation.infrastructure.dxdiag;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

// le parseur face a trois VRAIS rapports anonymises (#81, voir
// dxdiag/LISEZMOI.md). DxDiagParserTest verifie chaque regle sur des textes
// ecrits a la main ; ici, on verifie que DxDiag ecrit bien ce que nous
// croyons, sur windows 10 et 11, en francais et en anglais.
//
// les valeurs attendues ont ete lues a l'oeil dans chaque rapport, pas
// recopiees depuis la sortie du parseur
class DxDiagRapportsReelsTest {

    private static String lire(String fichier) throws IOException {
        try (InputStream in = DxDiagRapportsReelsTest.class.getResourceAsStream("/dxdiag/" + fichier)) {
            assertThat(in).as("fichier %s", fichier).isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    // ce que chaque rapport apporte :
    // - fixe amd : vrais coeurs lus dans "8-Core" (et non les 16 logiques),
    //   trois disques, deux ecrans virtuels en plus de la carte nvidia
    // - portable amd : "Ryzen 5 5500U" n'annonce pas ses coeurs, on retombe
    //   sur les 12 processeurs logiques. la puce radeon n'est pas nvidia
    // - fixe intel : windows 10, trois disques
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            // fichier,                       ram, disque,  mhz, coeurs, logiques, 32 bits, nvidia
            "reel-fixe-amd-nvidia.txt,       16384, 475, 3400,  8, false, false, true",
            "reel-portable-amd-francais.txt, 16384, 487, 2100, 12, true,  false, false",
            "reel-fixe-intel-windows-10.txt, 16384, 953, 3200,  4, true,  false, true"
    })
    @DisplayName("Les six valeurs d'un rapport reel sont lues")
    void lit_un_rapport_reel(String fichier, int ramMb, int storageGb, int cpuMhz, int cpuCores,
            boolean logiques, boolean is32bitOnly, boolean nvidia) throws IOException {
        assertThat(DxDiagParser.parse(lire(fichier))).isEqualTo(new DetectedHardware(
                ramMb, storageGb, cpuMhz, cpuCores, logiques, is32bitOnly, nvidia));
    }

    // le depot est public et garde tout son historique : ce test arrete un
    // rapport mal anonymise AVANT qu'il ne soit fusionne (RG-05)
    @ParameterizedTest
    @ValueSource(strings = {
            "reel-fixe-amd-nvidia.txt", "reel-portable-amd-francais.txt", "reel-fixe-intel-windows-10.txt"
    })
    @DisplayName("Un rapport reel ne contient ni nom de PC, ni identifiant, ni dossier personnel")
    void ne_contient_pas_de_donnee_personnelle(String fichier) throws IOException {
        assertThat(lire(fichier))
                .doesNotContainIgnoringCase("Machine name")
                .doesNotContainIgnoringCase("Machine Id")
                .doesNotContainIgnoringCase("\\Users\\");
    }
}
