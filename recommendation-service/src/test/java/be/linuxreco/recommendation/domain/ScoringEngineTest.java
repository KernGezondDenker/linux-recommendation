package be.linuxreco.recommendation.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.EnumSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Test unitaire du moteur de recommandation.
 *
 * C'est LE test exige par les consignes : "au moins un test unitaire
 * couvrant une fonctionnalite majeure d'un des services".
 *
 * Il ne demarre ni Spring, ni base, ni reseau : le moteur est une
 * fonction pure, donc mêmes entrées vers des mêmes sorties. C'est la justification
 * concrète du caractère sans état de recommendation-service
 */
class ScoringEngineTest {

    // ---- Donnees fictives, reprises de l'exemple de la premiere note
    // technique (document historique) : elles testent les regles du
    // moteur, pas le catalogue reel ----

    private static DistributionCandidate mint() {
        return new DistributionCandidate(1L, "Linux Mint",
                2048, 4096, 20, 1500, 2, 2, true, false, false,
                Map.of("OFFICE", 5, "GAMING", 3));
    }

    private static DistributionCandidate popOs() {
        return new DistributionCandidate(2L, "Pop!_OS",
                4096, 8192, 20, 2000, 2, 2, true, false, false,
                Map.of("OFFICE", 4, "GAMING", 5));
    }

    private static DistributionCandidate arch() {
        return new DistributionCandidate(3L, "Arch Linux",
                512, 2048, 2, 800, 1, 5, false, false, false,
                Map.of("OFFICE", 2, "GAMING", 4, "EDUCATION", 5));
    }

    // aucune RAM minimale publiee : sert au test du repli RG-01.
    // stockage 40 Go pour qu'elle soit ecartee par le stockage,
    // et non par la RAM
    private static DistributionCandidate sansRamMinimale() {
        return new DistributionCandidate(4L, "Sans RAM minimale",
                null, 4096, 40, null, null, 3, false, false, false,
                Map.of("OFFICE", 4));
    }

    // ---- Distributions du catalogue reel : exigences materielles de V2 et V5,
    // poids d'usage reduits aux cas utiles aux tests ----

private static DistributionCandidate ubuntuStudio() {
        return new DistributionCandidate(10L, "Ubuntu Studio",
                4096, 16384, 32, null, null, 1, true, false, false,
                Map.of("OFFICE", 4, "CREATIVE", 5));
    } 

private static DistributionCandidate cachyOs() {
        return new DistributionCandidate(11L, "CachyOS",
                3072, 8192, 30, null, null, 4, true, false, false,
                Map.of("OFFICE", 4, "CREATIVE", 4));
    }

private static DistributionCandidate zorin() {
        return new DistributionCandidate(12L, "Zorin OS Education",
                2048, null, 35, 1000, 2, 1, true, false, false,
                Map.of("OFFICE", 4, "CREATIVE", 3));
    }

private static DistributionCandidate linuxMintV23() {
        return new DistributionCandidate(13L, "Linux Mint",
                2048, null, 20, null, null, 1, false, false, false,
                Map.of("OFFICE", 4, "CREATIVE", 4));
    }

private static DistributionCandidate fedora() {
        return new DistributionCandidate(14L, "Fedora Workstation",
                4096, 8192, 15, 2000, 2, 3, false, false, false,
                Map.of("OFFICE", 4, "CREATIVE", 3));
    }

    private static DistributionCandidate xubuntu() {
        return xubuntu(true);
    }

    // V7. le parametre sert au test de non-regression : "le meme catalogue,
    // sans le fait is_lightweight"
    private static DistributionCandidate xubuntu(boolean isLightweight) {
        return new DistributionCandidate(6L, "Xubuntu",
                1024, 2048, 9, null, null, 1, true, false, isLightweight,
                Map.of("OFFICE", 4, "CREATIVE", 3));
    }

    /** 8192 Mo, GPU NVIDIA, niveau 2, usages bureautique + jeu. */
    private static UserProfile referenceProfile() {
        return new UserProfile(8192, 256, 8000, 4, false, true, 2,
                Set.of("OFFICE", "GAMING"), false);
    }

    /** Exemple du cahier des charges, section 2.3 */
    private static UserProfile creativeProfile() {
        return new UserProfile(8192, 256, 2400, 4, false, true, 2,
                Set.of("OFFICE", "CREATIVE"), false);
    }

    @Nested
    @DisplayName("Phase 1 - filtres eliminatoires")
    class Filters {

        @Test
        @DisplayName("Une RAM inferieure au minimum ecarte la distribution")
        void insufficientRamIsRejected() {
            var profile = new UserProfile(2048, 256, 8000, 4, false, false, 3, Set.of(), false);
            assertThat(ScoringEngine.isCompatible(popOs(), profile)).isFalse();
            assertThat(ScoringEngine.isCompatible(mint(), profile)).isTrue();
        }

        @Test
        @DisplayName("Une machine 32 bits ecarte les distributions 64 bits seules")
        void only32bitMachineRejects64bitOnly() {
            var profile = new UserProfile(8192, 256, 8000, 4, true, false, 3, Set.of(), false);
            assertThat(ScoringEngine.isCompatible(mint(), profile)).isFalse();
        }

        @Test
        @DisplayName("Le filtre est inclusif : la valeur minimale exacte passe")
        void minimumIsInclusive() {
            var exact = new UserProfile(4096, 20, 2000, 2, false, false, 3, Set.of(), false);
            assertThat(ScoringEngine.isCompatible(popOs(), exact)).isTrue();

            var justBelow = new UserProfile(4095, 20, 2000, 2, false, false, 3, Set.of(), false);
            assertThat(ScoringEngine.isCompatible(popOs(), justBelow)).isFalse();
        }

        // passe tous les filtres de popOs() (4096 / 20 / 2000 / 2) :
        // on ne degrade qu'un critere par test, sinon un filtre precedent
        // ecarterait la distribution et on testerait le mauvais critere
        private UserProfile machine(int ram, int storage, int mhz, int cores) {
            return new UserProfile(ram, storage, mhz, cores, false, false, 3, Set.of(), false);
        }

        @Test
        @DisplayName("Un stockage inferieur au minimum ecarte la distribution")
        void insufficientStorageIsRejected() {
            assertThat(ScoringEngine.isCompatible(popOs(), machine(8192, 19, 8000, 4))).isFalse();
        }

        @Test
        @DisplayName("Une frequence CPU inferieure au minimum ecarte la distribution")
        void insufficientCpuFrequencyIsRejected() {
            assertThat(ScoringEngine.isCompatible(popOs(), machine(8192, 256, 1999, 4))).isFalse();
        }

        @Test
        @DisplayName("Un nombre de coeurs inferieur au minimum ecarte la distribution")
        void insufficientCoresIsRejected() {
            assertThat(ScoringEngine.isCompatible(popOs(), machine(8192, 256, 8000, 1))).isFalse();
        }

        
        @Test
        @DisplayName("Une machine 32 bits accepte une distribution compatible 32 bits")
        void only32bitMachineAccepts32bitDistribution() {
            // aucune fixture existante n'a supports32bit = true ; nom fictif
            // pour ne pas la confondre avec les donnees reelles du registre
            var compatible32 = new DistributionCandidate(20L, "Distribution 32 bits",
                    512, 1024, 10, 1000, 1, 3, false, true, false, Map.of());
            var machine32Only = new UserProfile(8192, 256, 8000, 4, true, false, 3, Set.of(), false);

            assertThat(ScoringEngine.isCompatible(compatible32, machine32Only)).isTrue();
        }

    }

    @Nested
    @DisplayName("Exigences non publiees par l'editeur")
    class MissingRequirements {

        /** Plusieurs projets ne publient ni frequence ni nombre de coeurs. */
        private DistributionCandidate sansExigenceCpu() {
            return new DistributionCandidate(7L, "Sans exigence CPU",
                    2048, 4096, 20, null, null, 2, true, false, false,
                    Map.of("OFFICE", 4));
        }

        @Test
        @DisplayName("Un critere absent n'ecarte jamais une distribution")
        void nullRequirementIsNotFiltered() {
            var machineLente = new UserProfile(2048, 25, 600, 1, false, false, 2,
                    Set.of("OFFICE"), false);
            assertThat(ScoringEngine.isCompatible(sansExigenceCpu(), machineLente)).isTrue();
        }

        @Test
        @DisplayName("Une RAM recommandee absente ne rapporte aucun point de confort")
        void nullRecommendedRamGivesNoComfortBonus() {
            var sansRecommandation = new DistributionCandidate(8L, "Sans recommandation",
                    2048, null, 20, null, null, 2, true, false, false, Map.of());
            var grosseMachine = new UserProfile(65536, 500, 5000, 16, false, false, 2, Set.of(), false);

            assertThat(ScoringEngine.comfortScore(sansRecommandation, grosseMachine)).isZero();
        }
    }

    @Nested
    @DisplayName("Critere d'usage - normalisation min-max")
    class UsageCriterion {

        private DistributionCandidate withWeights(Map<String, Integer> weights) {
            return new DistributionCandidate(9L, "Test",
                    1024, 2048, 10, 500, 1, 3, false, false, false, weights);
        }

        private UserProfile selecting(Set<String> codes) {
            return new UserProfile(8192, 256, 8000, 4, false, false, 3, codes, false);
        }

        @Test
        @DisplayName("Le poids minimal rapporte 0 et le maximal rapporte 40")
        void boundsAreRespected() {
            assertThat(ScoringEngine.usageScore(
                    withWeights(Map.of("OFFICE", 1)), selecting(Set.of("OFFICE")))).isZero();
            assertThat(ScoringEngine.usageScore(
                    withWeights(Map.of("OFFICE", 5)), selecting(Set.of("OFFICE")))).isEqualTo(40);
        }

        @Test
        @DisplayName("Une moyenne de 3 rapporte exactement la moitie de l'amplitude")
        void middleOfScaleGivesHalf() {
            assertThat(ScoringEngine.usageScore(
                    withWeights(Map.of("OFFICE", 3)), selecting(Set.of("OFFICE")))).isEqualTo(20);
        }

        @Test
        @DisplayName("Cocher cinq usages ne depasse jamais l'amplitude de 40")
        void fiveUseCasesNeverExceedAmplitude() {
            var perfect = withWeights(Map.of("OFFICE", 5, "GAMING", 5, "CREATIVE", 5,
                    "DEVELOPMENT", 5, "EDUCATION", 5));
            var all = selecting(Set.of("OFFICE", "GAMING", "CREATIVE", "DEVELOPMENT", "EDUCATION"));

            assertThat(ScoringEngine.usageScore(perfect, all)).isEqualTo(40);
        }

        @Test
        @DisplayName("Un cas d'usage absent du catalogue compte pour le poids minimal")
        void missingWeightCountsAsMinimum() {
            var incomplete = withWeights(Map.of("OFFICE", 5)); // GAMING non code
            var both = selecting(Set.of("OFFICE", "GAMING"));

            // moyenne (5 + 1) / 2 = 3  ->  20 points
            assertThat(ScoringEngine.usageScore(incomplete, both)).isEqualTo(20);
        }

        @Test
        @DisplayName("LIMITE : la moyenne aplatit les ecarts quand tout est coche")
        void averagingFlattensDifferencesWhenEverythingIsChecked() {
            // Limite connue et assumee, documentee dans le cahier des
            // charges : un specialiste et un generaliste obtiennent le
            // meme score des lors que l'utilisateur coche les cinq axes.
            var specialist = withWeights(Map.of("OFFICE", 2, "GAMING", 5, "CREATIVE", 2,
                    "DEVELOPMENT", 3, "EDUCATION", 3));
            var generalist = withWeights(Map.of("OFFICE", 3, "GAMING", 3, "CREATIVE", 3,
                    "DEVELOPMENT", 3, "EDUCATION", 3));
            var all = selecting(Set.of("OFFICE", "GAMING", "CREATIVE", "DEVELOPMENT", "EDUCATION"));

            assertThat(ScoringEngine.usageScore(specialist, all))
                    .isEqualTo(ScoringEngine.usageScore(generalist, all));
        }
    }

    @Nested
    @DisplayName("Critere des pilotes - une case de la table par test")
    class DriverCriterion {

        private UserProfile withGpuAndSkill(boolean proprietaryGpu, int skill) {
            return new UserProfile(8192, 256, 8000, 4, false, proprietaryGpu, skill, Set.of(), false);
        }

        @Test
        @DisplayName("GPU sans pilote proprietaire : 0 quel que soit le niveau")
        void noProprietaryGpuIsAlwaysNeutral() {
            assertThat(ScoringEngine.driverScore(mint(), withGpuAndSkill(false, 1))).isZero();
            assertThat(ScoringEngine.driverScore(arch(), withGpuAndSkill(false, 5))).isZero();
        }

        @Test
        @DisplayName("Debutant, pilote fourni : +10")
        void beginnerWithShippedDriver() {
            assertThat(ScoringEngine.driverScore(mint(), withGpuAndSkill(true, 2))).isEqualTo(10);
        }

        @Test
        @DisplayName("Debutant, pilote absent : -15")
        void beginnerWithoutShippedDriver() {
            assertThat(ScoringEngine.driverScore(arch(), withGpuAndSkill(true, 1))).isEqualTo(-15);
        }

        @Test
        @DisplayName("Niveau intermediaire ou expert, pilote fourni : +5")
        void experiencedWithShippedDriver() {
            assertThat(ScoringEngine.driverScore(mint(), withGpuAndSkill(true, 3))).isEqualTo(5);
            assertThat(ScoringEngine.driverScore(mint(), withGpuAndSkill(true, 5))).isEqualTo(5);
        }

        @Test
        @DisplayName("Niveau intermediaire ou expert, pilote absent : 0")
        void experiencedWithoutShippedDriver() {
            assertThat(ScoringEngine.driverScore(arch(), withGpuAndSkill(true, 3))).isZero();
            assertThat(ScoringEngine.driverScore(arch(), withGpuAndSkill(true, 5))).isZero();
        }
    }

    @Nested
    @DisplayName("Exemple du cahier des charges, section 2.3 : le calcul detaille de six scores")
    class SpecificationExample {
        // Profil commun a tous ces tests (creativeProfile) :
        //   8192 Mo, 256 Go, 2400 MHz, 4 coeurs, GPU NVIDIA, niveau 2,
        //   usages coches : bureautique (OFFICE) + creation (CREATIVE).
        // Chaque test ecrit le calcul a la main. Le tableau complet et le
        // classement des quatorze distributions sont dans
        // SpecificationExampleTest, qui lit le vrai catalogue.
        // Normalisation : score final = (brut + 55) / 125 x 100, arrondi
        // (etendue 125 depuis le bonus de legerete, us #170). La case
        // n'est pas cochee : les bruts et le classement ne bougent pas,
        // seuls les scores affiches baissent un peu.
        @Test
        @DisplayName("Ubuntu Studio obtient 72")
        void ubuntuStudioScores72() {
            //   usage      moyenne(4, 5) = 4,5  ->  (4,5-1)/4 x 40 = +35
            //   competence -10 x |1-2|                           =   -10
            //   confort    8192 < 16384 (RAM recommandee)        =   0
            //   pilotes    niveau 2, GPU proprietaire, fournis   = +10
            //   brut = 35  ->  (35+55)/125 x 100 = 72
            var result = ScoringEngine.score(ubuntuStudio(), creativeProfile());
            assertThat(result.rawScore()).isEqualTo(35);
            assertThat(result.finalScore()).isEqualTo(72);
        }

        @Test
        @DisplayName("Linux Mint obtient 48")
        void linuxMintScores48() {
            //   usage      moyenne(4, 4) = 4    ->  (4-1)/4 x 40   = +30
            //   competence -10 x |1-2|                           = -10
            //   confort    non publié                            = 0
            //   pilotes    niveau 2, GPU proprietaire, NON fournis = -15
            //   brut = 5  ->  (5+55)/125 x 100 = 48
            // Resultat contre-intuitif documente au cahier (§2.3) : Mint perd
            // 15 points car les pilotes s'installent facilement mais ne sont
            // pas fournis d'origine (ships_proprietary_drivers = FALSE).
            var result = ScoringEngine.score(linuxMintV23(), creativeProfile());
            assertThat(result.rawScore()).isEqualTo(5);
            assertThat(result.finalScore()).isEqualTo(48);
        }

        @Test
        @DisplayName("CachyOS obtient 68")
        void cachyOsScores68() {
            //   usage      moyenne(4, 4) = 4    ->  (4-1)/4 x 40   = +30
            //   competence -10 x |4-2|                           = -20
            //   confort    8192 >= 8192 (RAM recommandee)        = +10
            //   pilotes    niveau 2, GPU proprietaire, fournis   = +10
            //   brut = 30  ->  (30+55)/125 x 100 = 68
            var result = ScoringEngine.score(cachyOs(), creativeProfile());
            assertThat(result.rawScore()).isEqualTo(30);
            assertThat(result.finalScore()).isEqualTo(68);
        }

        @Test
        @DisplayName("Zorin OS Education obtient 64")
        void zorinScores64() {
            //   usage      moyenne(4, 3) = 3,5  ->  (3,5-1)/4 x 40 = +25
            //   competence -10 x |1-2|                           = -10
            //   confort    RAM recommandee non publiee (null)    =   0
            //   pilotes    niveau 2, GPU proprietaire, fournis   = +10
            //   brut = 25  ->  (25+55)/125 x 100 = 64
            var result = ScoringEngine.score(zorin(), creativeProfile());
            assertThat(result.rawScore()).isEqualTo(25);
            assertThat(result.finalScore()).isEqualTo(64);
        }

        @Test
        @DisplayName("Fedora Workstation obtient 52")
        void fedoraScores52() {
            //   usage      moyenne(4, 3) = 3,5  ->  (3,5-1)/4 x 40 = +25
            //   competence -10 x |3-2|                           = -10
            //   confort    8192 >= 8192 (RAM recommandee)        = +10
            //   pilotes    niveau 2, GPU proprietaire, NON fournis = -15
            //   brut = 10  ->  (10+55)/125 x 100 = 52
            //   (48 avant V8 : CREATIVE valait 2, moyenne(4, 2) = 3)
            var result = ScoringEngine.score(fedora(), creativeProfile());
            assertThat(result.rawScore()).isEqualTo(10);
            assertThat(result.finalScore()).isEqualTo(52);
        }

        @Test
        @DisplayName("Xubuntu obtient 72 (case de legerete non cochee)")
        void xubuntuScores72() {
            //   usage      moyenne(4, 3) = 3,5  ->  (3,5-1)/4 x 40 = +25
            //   competence -10 x |1-2|                           = -10
            //   confort    8192 >= 2048 (RAM recommandee)        = +10
            //   pilotes    niveau 2, GPU proprietaire, fournis   = +10
            //   legerete   case non cochee                       =   0
            //   brut = 35  ->  (35+55)/125 x 100 = 72
            var result = ScoringEngine.score(xubuntu(), creativeProfile());
            assertThat(result.rawScore()).isEqualTo(35);
            assertThat(result.finalScore()).isEqualTo(72);
        }

        @Test
        @DisplayName("Chaque recommandation est accompagnee de ses motifs (RG-03)")
        void everyRecommendationCarriesItsReasons() {
            // Ubuntu Studio fournit les pilotes et l'utilisateur a une carte
            // NVIDIA : le motif correspondant doit apparaitre dans la reponse.
            var result = ScoringEngine.score(ubuntuStudio(), creativeProfile());
            assertThat(result.reasons()).isNotEmpty();
            assertThat(result.reasons()).contains(Reason.DRIVERS_INCLUDED);
        }
    }

    @Nested
    @DisplayName("Critere de legerete - une case de la table 2 x 2 par test (us #170)")
    class LightweightCriterion {

        // xubuntu (V7) pour la distribution legere, mint (V2) pour la non
        // legere

        // nom, brut et score affiche de chaque resultat, dans l'ordre
        private List<String> summary(ScoringEngine.Recommendation r) {
            return r.results().stream()
                    .map(s -> s.distribution().name() + " " + s.rawScore() + " " + s.finalScore())
                    .toList();
        }

        private UserProfile wishing(boolean prefersLightweight) {
            return new UserProfile(8192, 256, 8000, 4, false, false, 1,
                    Set.of("OFFICE"), prefersLightweight);
        }

        @Test
        @DisplayName("Case cochee, distribution legere : +10 et motif LIGHTWEIGHT_WISH")
        void wishAndLightweightGivesBonus() {
            assertThat(ScoringEngine.lightweightScore(xubuntu(), wishing(true))).isEqualTo(10);
            assertThat(ScoringEngine.score(xubuntu(), wishing(true)).reasons())
                    .contains(Reason.LIGHTWEIGHT_WISH);
        }

        @Test
        @DisplayName("Case cochee, distribution non legere : 0, aucun malus, aucun motif")
        void wishButNotLightweightGivesNothing() {
            assertThat(ScoringEngine.lightweightScore(linuxMintV23(), wishing(true))).isZero();
            assertThat(ScoringEngine.score(linuxMintV23(), wishing(true)).reasons())
                    .doesNotContain(Reason.LIGHTWEIGHT_WISH);
        }

        @Test
        @DisplayName("Case non cochee, distribution legere : 0, aucun motif")
        void noWishButLightweightGivesNothing() {
            assertThat(ScoringEngine.lightweightScore(xubuntu(), wishing(false))).isZero();
            assertThat(ScoringEngine.score(xubuntu(), wishing(false)).reasons())
                    .doesNotContain(Reason.LIGHTWEIGHT_WISH);
        }

        @Test
        @DisplayName("Case non cochee, distribution non legere : 0, aucun motif")
        void noWishAndNotLightweightGivesNothing() {
            assertThat(ScoringEngine.lightweightScore(linuxMintV23(), wishing(false))).isZero();
            assertThat(ScoringEngine.score(linuxMintV23(), wishing(false)).reasons())
                    .doesNotContain(Reason.LIGHTWEIGHT_WISH);
        }

        @Test
        @DisplayName("Le bonus s'ajoute au brut sans toucher aux autres criteres")
        void bonusAddsExactlyTenToRawScore() {
            int without = ScoringEngine.score(xubuntu(), wishing(false)).rawScore();
            int with    = ScoringEngine.score(xubuntu(), wishing(true)).rawScore();

            assertThat(with - without).isEqualTo(ScoringEngine.LIGHTWEIGHT_BONUS);
        }

        @Test
        @DisplayName("Non-regression : case non cochee, le classement est celui d'avant la us #170")
        void uncheckedBoxKeepsPreviousRanking() {
            // memes distributions, une fois avec xubuntu legere, une fois
            // avec xubuntu "non legere" (= le catalogue d'avant). si la
            // case n'est pas cochee, le fait ne doit avoir AUCUN effet :
            // memes bruts, meme ordre, memes scores affiches
            var withFact = ScoringEngine.recommend(
                    List.of(cachyOs(), ubuntuStudio(), xubuntu(true), zorin(), fedora()),
                    creativeProfile());
            var withoutFact = ScoringEngine.recommend(
                    List.of(cachyOs(), ubuntuStudio(), xubuntu(false), zorin(), fedora()),
                    creativeProfile());

            assertThat(summary(withFact)).isEqualTo(summary(withoutFact));
        }

        @Test
        @DisplayName("Case cochee : le bonus fait passer Xubuntu devant une distribution mieux notee")
        void checkedBoxCanChangeRanking() {
            // profil de l'exemple du cahier, avec la case cochee, sur six
            // distributions seulement (le vrai catalogue : voir
            // SpecificationExampleTest).
            // xubuntu : usage moyenne(4, 3) = 3,5 -> +25 ; competence
            // -10 x |1-2| = -10 ; confort 8192 >= 2048 -> +10 ;
            // pilotes fournis, niveau 2 -> +10 ; legerete -> +10
            //   sans la case : brut 35 (egalite avec ubuntu studio)
            //   avec la case : brut 45 -> (45+55)/125 x 100 = 80, en tete
            var avec = new UserProfile(8192, 256, 2400, 4, false, true, 2,
                    Set.of("OFFICE", "CREATIVE"), true);

            assertThat(ScoringEngine.score(xubuntu(), creativeProfile()).rawScore()).isEqualTo(35);
            var scored = ScoringEngine.score(xubuntu(), avec);
            assertThat(scored.rawScore()).isEqualTo(45);
            assertThat(scored.finalScore()).isEqualTo(80);

            // une distribution fictive, a 5 points devant xubuntu sans la
            // case : usage +30, competence -10, confort +10, pilotes +10
            // = brut 40. CachyOS tenait ce role avant V12, mais sa note
            // peut encore changer ; ce test verifie une regle du moteur,
            // il ne doit pas dependre du catalogue
            var rivale = new DistributionCandidate(99L, "Rivale fictive",
                    3072, 8192, 30, null, null, 3, true, false, false,
                    Map.of("OFFICE", 4, "CREATIVE", 4));
            var candidates = List.of(rivale, ubuntuStudio(), linuxMintV23(), zorin(), fedora(), xubuntu());

            // sans la case, la rivale est devant ; avec, xubuntu la depasse
            assertThat(ScoringEngine.recommend(candidates, creativeProfile()).results())
                    .extracting(s -> s.distribution().name())
                    .containsExactly("Rivale fictive", "Xubuntu", "Ubuntu Studio");
            assertThat(ScoringEngine.recommend(candidates, avec).results())
                    .extracting(s -> s.distribution().name())
                    .containsExactly("Xubuntu", "Rivale fictive", "Ubuntu Studio");
        }
    }

    @Nested
    @DisplayName("Normalisation et regles de gestion")
    class Normalisation {

        @Test
        @DisplayName("L'etendue du brut est de 125 points (-55 a +70)")
        void rawRangeIs125Points() {
            assertThat(ScoringEngine.RAW_MIN).isEqualTo(-55);
            assertThat(ScoringEngine.RAW_MAX).isEqualTo(70);
            assertThat(ScoringEngine.RAW_MAX - ScoringEngine.RAW_MIN).isEqualTo(125);
        }

        @Test
        @DisplayName("Le pire et le meilleur cas reels atteignent exactement 0 et 100")
        void extremeCasesReachBounds() {
            // les bornes ne sont pas seulement des constantes : on construit
            // les deux cas extremes et on verifie que le moteur les atteint.
            // si un critere change sans que RAW_MIN / RAW_MAX suivent, ce
            // test casse
            var parfaite = new DistributionCandidate(30L, "Parfaite",
                    1024, 2048, 10, null, null, 1, true, false, true,
                    Map.of("OFFICE", 5));
            var debutantComble = new UserProfile(8192, 256, 2000, 4, false, true, 1,
                    Set.of("OFFICE"), true);

            var pire = new DistributionCandidate(31L, "Pire",
                    1024, 2048, 10, null, null, 5, false, false, false,
                    Map.of("OFFICE", 1));
            var debutantDecu = new UserProfile(1024, 256, 2000, 4, false, true, 1,
                    Set.of("OFFICE"), true);

            var best  = ScoringEngine.score(parfaite, debutantComble);
            var worst = ScoringEngine.score(pire, debutantDecu);

            assertThat(best.rawScore()).isEqualTo(ScoringEngine.RAW_MAX);
            assertThat(best.finalScore()).isEqualTo(100);
            assertThat(worst.rawScore()).isEqualTo(ScoringEngine.RAW_MIN);
            assertThat(worst.finalScore()).isZero();
        }

        @Test
        @DisplayName("Les bornes du score brut donnent bien 0 et 100")
        void boundsMapToZeroAndHundred() {
            assertThat(ScoringEngine.toFinalScore(ScoringEngine.RAW_MIN)).isZero();
            assertThat(ScoringEngine.toFinalScore(ScoringEngine.RAW_MAX)).isEqualTo(100);
        }

        
        @Test
        @DisplayName("normalize renvoie 0 quand min = max (pas de division par zero)")
        void normalizeWithEmptyRangeReturnsZero() {
            // inatteignable par recommend() avec les constantes actuelles :
            // le garde-fou protege une future externalisation des bornes
            assertThat(ScoringEngine.normalize(3, 5, 5, 40)).isZero();
        }

        @Test
        @DisplayName("RG-01 : une reponse est produite meme si aucune machine ne convient")
        void alwaysReturnsSomething() {
            var tinyMachine = new UserProfile(256, 1, 100, 1, false, false, 1, Set.of(), false);
            var result = ScoringEngine.recommend(List.of(mint(), popOs(), arch()), tinyMachine).results();

            assertThat(result).isNotEmpty();
            // Repli RG-01 : les distributions les plus legeres sont retenues
            // (l'ordre suit ensuite le score, la regle n'impose pas d'ordre).
            assertThat(result)
                    .extracting(s -> s.distribution().name())
                    .containsExactlyInAnyOrder("Arch Linux", "Linux Mint", "Pop!_OS");
        }

        @Test
        @DisplayName("RG-01 : la reponse signale le repli quand aucune distribution ne convient")
        void fallbackIsFlagged() {
            // machine minuscule : aucune distro ne passe les filtres -> plan B
            var tinyMachine = new UserProfile(256, 1, 100, 1, false, false, 1, Set.of(), false);
            var result = ScoringEngine.recommend(List.of(mint(), popOs(), arch()), tinyMachine);

            assertThat(result.fallbackApplied()).isTrue();
        }

        
        @Test
        @DisplayName("RG-01 : une RAM minimale non publiee compte comme la plus legere dans le repli")
        void fallbackTreatsMissingMinRamAsLightest() {
            // aucune distro ne passe : arch, mint et pop!_os par la RAM,
            // sansRamMinimale (RAM non publiee) par le stockage (1 Go < 40 Go)
            var tinyMachine = new UserProfile(256, 1, 100, 1, false, false, 1, Set.of(), false);
            var result = ScoringEngine.recommend(
                    List.of(popOs(), sansRamMinimale(), mint(), arch()), tinyMachine);

            assertThat(result.fallbackApplied()).isTrue();
            // tri par RAM minimale : sansRamMinimale (null -> 0), arch (512),
            // mint (2048) sont retenues ; pop!_os (4096), la plus lourde, est ecartee
            assertThat(result.results())
                    .extracting(s -> s.distribution().name())
                    .containsExactlyInAnyOrder("Sans RAM minimale", "Arch Linux", "Linux Mint");
        }

        // une distribution qui n'annonce que les exigences donnees
        private DistributionCandidate requiring(long id, String name, Integer ramMb, Integer storageGb,
                                                Integer cpuMhz, Integer cpuCores, boolean supports32bit) {
            return new DistributionCandidate(id, name, ramMb, null, storageGb, cpuMhz, cpuCores,
                    3, false, supports32bit, false, Map.of("OFFICE", 4));
        }

        @Test
        @DisplayName("RG-01 : une distribution qui ne publie aucune exigence ne cache pas le repli")
        void fallbackIsFlaggedWhenOnlySilentDistributionsPass() {
            var silent = requiring(20L, "Muette", null, null, null, null, false);
            var tinyMachine = new UserProfile(256, 1, 100, 1, false, false, 1, Set.of(), false);

            // elle passe les filtres, donc la liste des compatibles n'est pas vide
            assertThat(ScoringEngine.isCompatible(silent, tinyMachine)).isTrue();
            assertThat(ScoringEngine.recommend(List.of(mint(), silent), tinyMachine).fallbackApplied()).isTrue();
        }

        // une seule exigence publiee et satisfaite suffit, quelle qu'elle soit.
        // une ligne par exigence : en oublier une dans le moteur se voit
        @ParameterizedTest(name = "ram {0}, stockage {1}, frequence {2}, coeurs {3}")
        @CsvSource({
                "512,  ,     ,  ",
                "   , 1,     ,  ",
                "   ,  , 1000,  ",
                "   ,  ,     , 1"
        })
        void onePublishedRequirementIsEnough(Integer ramMb, Integer storageGb, Integer cpuMhz, Integer cpuCores) {
            var candidate = requiring(21L, "Une exigence", ramMb, storageGb, cpuMhz, cpuCores, false);

            assertThat(ScoringEngine.recommend(List.of(candidate), referenceProfile()).fallbackApplied()).isFalse();
        }

        @Test
        @DisplayName("RG-01 : le repli ne propose pas de 64 bits a une machine 32 bits")
        void fallbackKeepsTheArchitecture() {
            var heavy32bit = requiring(22L, "Lourde 32 bits", 8192, null, null, null, true);
            var old32bit = new UserProfile(256, 80, 1600, 1, true, false, 1, Set.of("OFFICE"), false);

            var result = ScoringEngine.recommend(List.of(mint(), arch(), heavy32bit), old32bit);

            assertThat(result.fallbackApplied()).isTrue();
            // la seule 32 bits, bien qu'elle soit la plus exigeante en ram
            assertThat(result.results())
                    .extracting(s -> s.distribution().name())
                    .containsExactly("Lourde 32 bits");
        }

        @Test
        @DisplayName("RG-01 : une reponse est produite meme si le catalogue n'a aucune distribution 32 bits")
        void fallbackAnswersWithoutAny32bitDistribution() {
            var old32bit = new UserProfile(256, 80, 1600, 1, true, false, 1, Set.of("OFFICE"), false);

            var result = ScoringEngine.recommend(List.of(mint(), popOs(), arch()), old32bit);

            assertThat(result.fallbackApplied()).isTrue();
            assertThat(result.results()).hasSize(3);
        }

        @Test
        @DisplayName("RG-01 : a RAM egale, la selection du repli ne depend pas de l'ordre du catalogue")
        void fallbackSelectionIgnoresTheCatalogueOrder() {
            // quatre candidates a 512 Mo pour trois places
            var a = requiring(23L, "A", 512, null, null, null, false);
            var b = requiring(24L, "B", 512, null, null, null, false);
            var c = requiring(25L, "C", 512, null, null, null, false);
            var d = requiring(26L, "D", 512, null, null, null, false);
            var tinyMachine = new UserProfile(256, 1, 100, 1, false, false, 1, Set.of("OFFICE"), false);

            assertThat(ScoringEngine.recommend(List.of(a, b, c, d), tinyMachine))
                    .isEqualTo(ScoringEngine.recommend(List.of(d, c, b, a), tinyMachine));
        }

        @Test
        @DisplayName("RG-01 : pas d'indicateur de repli quand des distributions conviennent")
        void noFallbackWhenEligible() {
            // machine confortable (8 Go) : les filtres laissent passer des distros -> pas de plan B
            var result = ScoringEngine.recommend(List.of(mint(), popOs(), arch()), referenceProfile());

            assertThat(result.fallbackApplied()).isFalse();
        }

        @Test
        @DisplayName("RG-02 : jamais plus de trois resultats")
        void neverMoreThanThreeResults() {
            var many = List.of(mint(), popOs(), arch(), mint(), popOs());
            assertThat(ScoringEngine.recommend(many, referenceProfile()).results()).hasSizeLessThanOrEqualTo(3);
        }

        @Test
        @DisplayName("Le moteur est deterministe : deux appels identiques donnent le meme resultat")
        void isDeterministic() {
            var first  = ScoringEngine.recommend(List.of(mint(), popOs(), arch()), referenceProfile());
            var second = ScoringEngine.recommend(List.of(mint(), popOs(), arch()), referenceProfile());

            assertThat(first).isEqualTo(second);
        }

        @Test
        @DisplayName("Un ecart de competence nul produit un motif (§2.3 v2.9)")
        void aZeroSkillGapProducesAReason() {
            // mint() a une difficulte de 2, referenceProfile() un niveau de
            // 2 : l'ecart est nul, donc le critere vaut 0
            var result = ScoringEngine.score(mint(), referenceProfile());

            assertThat(result.reasons()).contains(Reason.SKILL_MATCH);
        }

        @Test
        @DisplayName("Un critere nul sur une echelle ascendante reste muet (§2.3 v2.9)")
        void aZeroUsageScoreStaysSilent() {
            // aucun usage coche : le critere d'usage vaut 0, et son echelle
            // commence a zero - il ne doit donc produire aucun motif
            var sansUsage = new UserProfile(8192, 256, 8000, 4, false, true, 2, Set.of(), false);
            var result = ScoringEngine.score(mint(), sansUsage);

            assertThat(result.reasons()).doesNotContain(Reason.USAGE_MATCH);
        }
    }

    @Nested
    @DisplayName("RG-03 : motifs")
    class Reasons {

        @Test
        @DisplayName("Une distribution plus difficile que le niveau declare produit SKILL_HARDER")
        void harderDistributionProducesSkillHarder() {
            // fedora : difficulte 3 ; referenceProfile : niveau 2 -> 3 > 2
            var result = ScoringEngine.score(fedora(), referenceProfile());

            assertThat(result.reasons()).contains(Reason.SKILL_HARDER);
            // les deux AUTRES motifs de competence doivent etre absents
            assertThat(result.reasons()).doesNotContain(Reason.SKILL_MATCH, Reason.SKILL_EASIER);
        }

        @Test
        @DisplayName("Une distribution plus facile que le niveau declare produit SKILL_EASIER")
        void easierDistributionProducesSkillEasier() {
            // ubuntuStudio : difficulte 1 ; referenceProfile : niveau 2 -> 1 < 2
            var result = ScoringEngine.score(ubuntuStudio(), referenceProfile());

            assertThat(result.reasons()).contains(Reason.SKILL_EASIER);
            // les deux AUTRES motifs de competence doivent etre absents
            assertThat(result.reasons()).doesNotContain(Reason.SKILL_MATCH, Reason.SKILL_HARDER);
        }

        @Test
        @DisplayName("Il y a toujours exactement un motif de competence")
        void exactlyOneSkillReason() {
            Set<Reason> skillReasons = EnumSet.of(Reason.SKILL_MATCH, Reason.SKILL_HARDER, Reason.SKILL_EASIER);

            for (var distribution : List.of(mint(), fedora(), ubuntuStudio())) {
                var result = ScoringEngine.score(distribution, referenceProfile());

                assertThat(result.reasons())
                    .as(distribution.name())
                    .filteredOn(skillReasons::contains)
                    .hasSize(1);
            }
        }

        @Test
        @DisplayName("Pilote absent pour un debutant : DRIVERS_MANUAL")
        void beginnerWithoutDriversProducesDriversManual() {
            // arch : pilotes non fournis ; referenceProfile : carte NVIDIA, niveau 2 (debutant, <= 2) -> -15
            var result = ScoringEngine.score(arch(), referenceProfile());

            assertThat(result.reasons()).contains(Reason.DRIVERS_MANUAL);
            // le motif contraire doit etre absent
            assertThat(result.reasons()).doesNotContain(Reason.DRIVERS_INCLUDED);
        }
    }

    // a score egal, l'ordre de la base ne doit plus decider : findAll() ne
    // trie ni en mysql ni en mongo. regle retenue avec Kern (tache Taiga
    // de la regle de departage) : la distribution qui laisse le plus de
    // marge a la machine passe devant. ordre des criteres : score brut,
    // ram minimale, frequence minimale, nom, id. une exigence non publiee
    // passe en dernier : inconnue ne veut pas dire legere
    @Nested
    @DisplayName("Departage des egalites de score")
    class TieBreak {

        // assez puissant pour que toutes les candidates passent la phase 1
        private final UserProfile profil = new UserProfile(16384, 512, 3000, 8,
                false, false, 2, Set.of("OFFICE"), false);

        // meme score brut (30) pour toutes : difficulte 2 = niveau declare,
        // ram recommandee absente (confort 0), pilotes sans objet, OFFICE 4.
        // seules la ram et la frequence minimales, le nom et l'id varient
        private DistributionCandidate candidate(long id, String name, Integer minRamMb, Integer minCpuMhz) {
            return new DistributionCandidate(id, name, minRamMb, null, 10, minCpuMhz, null,
                    2, false, false, false, Map.of("OFFICE", 4));
        }

        private List<String> ranking(List<DistributionCandidate> candidates) {
            return ScoringEngine.recommend(candidates, profil).results().stream()
                    .map(s -> s.distribution().name())
                    .toList();
        }

        // dans chaque test, l'ordre d'entree est l'inverse de l'ordre
        // attendu : sans regle de departage, le tri stable le garderait
        @Test
        @DisplayName("A score egal, la RAM minimale la plus basse passe devant")
        void lowerMinimumRamComesFirst() {
            var lourde = candidate(1L, "Lourde", 4096, null);
            var legere = candidate(2L, "Legere", 2048, null);
            assertThat(ranking(List.of(lourde, legere))).containsExactly("Legere", "Lourde");
        }

        @Test
        @DisplayName("A RAM egale, la frequence minimale la plus basse passe devant")
        void lowerCpuFrequencyBreaksRamTie() {
            // meme ram : la frequence minimale tranche, la plus basse d'abord
            var exigeante = candidate(1L, "Exigeante", 2048, 2000);
            var sobre = candidate(2L, "Sobre", 2048, 1000);
            assertThat(ranking(List.of(exigeante, sobre))).containsExactly("Sobre", "Exigeante");
        }

        @Test
        @DisplayName("Une RAM minimale non publiee passe apres une RAM publiee")
        void unpublishedRamComesLast() {
            var inconnue = candidate(1L, "Inconnue", null, null);
            var publiee = candidate(2L, "Publiee", 4096, null);
            // 4096 est lourd, mais connu : il passe devant l'inconnu
            assertThat(ranking(List.of(inconnue, publiee))).containsExactly("Publiee", "Inconnue");
        }

        @Test
        @DisplayName("A RAM egale, une frequence non publiee passe apres une frequence publiee")
        void unpublishedCpuComesLast() {
            var inconnue = candidate(1L, "Inconnue", 2048, null);
            var publiee = candidate(2L, "Publiee", 2048, 2000);
            // 2000 MHz est une exigence elevee, mais connue : elle passe devant l'inconnue
            assertThat(ranking(List.of(inconnue, publiee))).containsExactly("Publiee", "Inconnue");
        }

        @Test
        @DisplayName("A exigences identiques, l'ordre alphabetique du nom departage")
        void nameBreaksIdenticalRequirements() {
            var beta = candidate(1L, "Beta", 2048, 1000);
            var alpha = candidate(2L, "Alpha", 2048, 1000);
            assertThat(ranking(List.of(beta, alpha))).containsExactly("Alpha", "Beta");
        }

        @Test
        @DisplayName("A nom identique, l'id departage : le classement est toujours total")
        void idBreaksIdenticalNames() {
            // le nom seul n'est pas unique en base (contrainte sur nom + version)
            var r = ScoringEngine.recommend(List.of(
                    candidate(2L, "Meme", 2048, 1000),
                    candidate(1L, "Meme", 2048, 1000)), profil).results();
            assertThat(r).extracting(s -> s.distribution().id()).containsExactly(1L, 2L);
        }

        @Test
        @DisplayName("Le classement ne depend plus de l'ordre de la liste recue")
        void resultDoesNotDependOnInputOrder() {
            // quatre candidates : chaque niveau de la regle est sollicite
            var candidates = List.of(
                    candidate(1L, "A", 4096, null),
                    candidate(2L, "B", 2048, 2000),
                    candidate(3L, "C", 2048, 1000),
                    candidate(4L, "D", null, null));
            assertThat(ranking(candidates)).isEqualTo(ranking(candidates.reversed()));
        }

        @Test
        @DisplayName("Le score reste le premier critere : le departage ne joue qu'a egalite")
        void scoreRemainsTheFirstCriterion() {
            // OFFICE 5 au lieu de 4 : 40 points au lieu de 30, malgre 8 Go de RAM
            var lourdeMieuxNotee = new DistributionCandidate(1L, "Lourde", 8192, null, 10, 3000, null,
                    2, false, false, false, Map.of("OFFICE", 5));
            var legere = candidate(2L, "Legere", 1024, 500);
            assertThat(ranking(List.of(legere, lourdeMieuxNotee))).containsExactly(lourdeMieuxNotee.name(), legere.name());
        }
    }
}
