package be.linuxreco.recommendation.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Les chiffres publies au cahier des charges (§2.3), recalcules sur le VRAI
 * catalogue (Taiga #184).
 *
 * ScoringEngineTest verifie les regles du moteur avec des distributions
 * ecrites a la main. Ici, on verifie que les documents disent vrai : si une
 * migration change le catalogue, un de ces tests casse, et il faut alors
 * corriger le nombre attendu ET le document.
 */
class SpecificationExampleTest {

    private static List<DistributionCandidate> catalogue;

    @BeforeAll
    static void readCatalogue() throws IOException {
        catalogue = ReferenceCatalogue.read();
    }

    /** L'exemple du cahier : 8192 Mo, 2400 MHz, NVIDIA, bureautique et creation. */
    private static UserProfile example(int skillLevel, boolean prefersLightweight) {
        return new UserProfile(8192, 256, 2400, 4, false, true, skillLevel,
                Set.of("OFFICE", "CREATIVE"), prefersLightweight);
    }

    /** Une machine 32 bits, un debutant, bureautique. */
    private static UserProfile old32bitMachine(int ramMb) {
        return new UserProfile(ramMb, 80, 1600, 1, true, false, 1, Set.of("OFFICE"), true);
    }

    // "Manjaro 84" : le nom et le score affiche, dans l'ordre du classement
    private static List<String> results(UserProfile profile) {
        return ScoringEngine.recommend(catalogue, profile).results().stream()
                .map(s -> s.distribution().name() + " " + s.finalScore())
                .toList();
    }

    private static DistributionCandidate named(String name) {
        return catalogue.stream()
                .filter(d -> d.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("distribution absente du catalogue : " + name));
    }

    // ---- niveau 2 : l'exemple complet ----

    // le tableau du §2.3, colonne par colonne : une erreur de recopie dans
    // un seul critere se voit, meme si une autre la compense dans le total
    @ParameterizedTest(name = "{0} : {6}")
    @CsvSource({
            // distribution,     usage, competence, confort, pilotes, brut, final
            "Manjaro,              30,   0, 10,  10,  50, 84",
            "Xubuntu,              25, -10, 10,  10,  35, 72",
            "Ubuntu Studio,        35, -10,  0,  10,  35, 72",
            "Bazzite,              25,   0,  0,  10,  35, 72",
            "CachyOS,              30, -20, 10,  10,  30, 68",
            "Ubuntu,               30, -10,  0,  10,  30, 68",
            "Zorin OS Education,   25, -10,  0,  10,  25, 64",
            "MX Linux,             25,   0, 10, -15,  20, 60",
            "Arch Linux,           20, -20,  0,  10,  10, 52",
            "Fedora Workstation,   25, -10, 10, -15,  10, 52",
            "antiX,                20, -10, 10, -15,   5, 48",
            "Linux Mint,           30, -10,  0, -15,   5, 48",
            "Debian,               25, -20, 10, -15,   0, 44",
            "Gentoo,               20, -30,  0, -15, -25, 24"
    })
    void everyCellOfTheExampleTableIsRight(String name, int usage, int skill, int comfort,
                                           int driver, int raw, int displayed) {
        var d = named(name);
        var profile = example(2, false);

        assertThat(ScoringEngine.isCompatible(d, profile)).isTrue();
        assertThat(ScoringEngine.usageScore(d, profile)).as("usage").isEqualTo(usage);
        assertThat(ScoringEngine.skillScore(d, profile)).as("competence").isEqualTo(skill);
        assertThat(ScoringEngine.comfortScore(d, profile)).as("confort").isEqualTo(comfort);
        assertThat(ScoringEngine.driverScore(d, profile)).as("pilotes").isEqualTo(driver);
        assertThat(ScoringEngine.score(d, profile).rawScore()).as("brut").isEqualTo(raw);
        assertThat(ScoringEngine.score(d, profile).finalScore()).as("final").isEqualTo(displayed);
    }

    // le tableau ci-dessus a quatorze lignes : une quinzieme distribution
    // passerait inapercue sans ce test
    @Test
    @DisplayName("Le tableau du cahier couvre tout le catalogue")
    void exampleTableCoversTheWholeCatalogue() {
        assertThat(catalogue).hasSize(14);
    }

    @Test
    @DisplayName("Niveau 2 : Manjaro, Xubuntu, Ubuntu Studio")
    void levelTwoExample() {
        // Xubuntu, Ubuntu Studio et Bazzite sont a egalite (brut 35) :
        // Xubuntu passe devant, car elle demande le moins de RAM
        assertThat(results(example(2, false)))
                .containsExactly("Manjaro 84", "Xubuntu 72", "Ubuntu Studio 72");
    }

    @Test
    @DisplayName("Niveau 2, case de legerete cochee : Xubuntu creuse l'ecart sur Ubuntu Studio")
    void levelTwoExampleWithTheLightweightBox() {
        assertThat(results(example(2, true)))
                .containsExactly("Manjaro 84", "Xubuntu 80", "Ubuntu Studio 72");
    }

    @Test
    @DisplayName("Meme profil au niveau 3 : CachyOS, Fedora Workstation, Manjaro")
    void sameProfileAtLevelThree() {
        // les trois sont a egalite (brut 35) : CachyOS passe devant, car
        // elle demande 3072 Mo de RAM contre 4096 pour Fedora. Manjaro ne
        // publie pas de RAM minimale, et une exigence inconnue passe en
        // dernier
        assertThat(results(example(3, false)))
                .containsExactly("CachyOS 72", "Fedora Workstation 72", "Manjaro 72");
    }

    // ---- niveau 5 ----

    @Test
    @DisplayName("Niveau 5, developpement : Debian, CachyOS, Fedora Workstation")
    void levelFiveDeveloper() {
        // avant V11, aucune distribution ne depassait le niveau 3.
        //   Debian  : usage +30, competence -10, confort +10 = 30
        //   CachyOS : usage +30, competence -10, confort +10 = 30
        //   Fedora  : usage +40, competence -20, confort +10 = 30
        //   Gentoo  : usage +30, competence   0, confort   0 = 30
        // egalite departagee par la RAM : 1024, 3072, 4096, puis non
        // publiee. Gentoo sort donc du trio depuis V12
        var profile = new UserProfile(16384, 512, 2800, 8, false, false, 5, Set.of("DEVELOPMENT"), false);

        assertThat(results(profile))
                .containsExactly("Debian 68", "CachyOS 68", "Fedora Workstation 68");
    }

    // ---- machine 32 bits ----

    @Test
    @DisplayName("Machine 32 bits de 1 Go : antiX convient, donc pas d'avertissement RG-01")
    void old32bitMachineNoLongerNeedsTheFallback() {
        var recommendation = ScoringEngine.recommend(catalogue, old32bitMachine(1024));

        assertThat(recommendation.fallbackApplied()).isFalse();
        // deux resultats et non trois : seules antiX et Gentoo sont en 32 bits
        assertThat(results(old32bitMachine(1024))).containsExactly("antiX 60", "Gentoo 28");
    }

    // ---- repli RG-01 (Taiga #241) ----

    // sous 512 Mo, seule Gentoo passe les filtres, parce qu'elle ne publie
    // aucune exigence : cela ne prouve pas qu'elle convient, il faut
    // prevenir. 128 Mo est le minimum que l'api accepte, 511 la derniere
    // valeur sous l'exigence d'antiX
    @ParameterizedTest(name = "{0} Mo en 32 bits : avertissement, antiX puis Gentoo")
    @ValueSource(ints = {128, 256, 511})
    void tiny32bitMachineGetsTheWarning(int ramMb) {
        var recommendation = ScoringEngine.recommend(catalogue, old32bitMachine(ramMb));

        assertThat(recommendation.fallbackApplied()).isTrue();
        // Manjaro, 64 bits, n'est pas proposee : elle ne demarrerait pas
        assertThat(results(old32bitMachine(ramMb))).containsExactly("antiX 52", "Gentoo 28");
    }

    @Test
    @DisplayName("Machine 64 bits avec 1 Go de stockage : avertissement, Manjaro ne le cache plus")
    void tinyStorageGetsTheWarning() {
        // l'exemple du cahier, stockage excepte. Manjaro et Gentoo passent
        // les filtres sans rien publier ; Arch Linux, la moins exigeante des
        // autres, demande 2 Go
        var profile = new UserProfile(8192, 1, 2400, 4, false, true, 2, Set.of("OFFICE", "CREATIVE"), false);

        assertThat(ScoringEngine.recommend(catalogue, profile).fallbackApplied()).isTrue();
        assertThat(results(profile)).containsExactly("Manjaro 84", "Arch Linux 52", "Gentoo 24");
    }

    // ---- demonstration de la bascule ----

    @Test
    @DisplayName("Profil de docs/demo-bascule.md : Xubuntu, Zorin OS Education, Ubuntu")
    void databaseSwitchDemoProfile() {
        var profile = new UserProfile(8192, 256, 3000, 4, false, true, 1, Set.of("OFFICE", "EDUCATION"), true);

        assertThat(results(profile))
                .containsExactly("Xubuntu 88", "Zorin OS Education 80", "Ubuntu 72");
    }
}
