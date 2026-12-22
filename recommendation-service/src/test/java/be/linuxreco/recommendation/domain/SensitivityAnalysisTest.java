package be.linuxreco.recommendation.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Analyse de sensibilite du classement (NF-06, grille de codage §6, us #113).
 *
 * Question posee : si nous nous sommes trompes d'un point sur UNE note du
 * catalogue, l'utilisateur recoit-il les memes trois distributions ?
 *
 * Pour chaque profil representatif, on modifie chaque note de -1 puis de
 * +1, une seule a la fois, et on compare le top 3 a celui du vrai
 * catalogue. Le detail est ecrit dans target/nf-06-rapport.md.
 *
 * Ces tests n'affirment PAS que le classement est stable : ils figent ce
 * qui a ete mesure et documente dans docs/mesures/nf-06.md. Si l'un d'eux
 * casse, c'est que le catalogue ou le moteur a change : relire le rapport,
 * puis mettre a jour les nombres ci-dessous ET le document.
 */
class SensitivityAnalysisTest {

    // la reponse de GET /api/v1/distributions, verifiee par les tests de
    // catalog-service sur mysql et sur mongo. la lire ici, plutot que de
    // recopier les notes, evite d'analyser un catalogue perime.
    // cout assume : ce test a besoin du depot complet, pas seulement de
    // recommendation-service (c'est le cas en CI et sur nos postes)
    private static final Path CATALOGUE =
            Path.of("../catalog-service/src/test/resources/attendu/distributions.json");

    private static final Path REPORT = Path.of("target/nf-06-rapport.md");

    private static final String DIFFICULTY = "difficulté";

    /** Une note du catalogue, modifiee d'un point. */
    private record Perturbation(String distribution, String note, int before, int after,
                                List<DistributionCandidate> catalogue) {
    }

    /** Une perturbation qui remplace une distribution du top 3 par une autre. */
    private record Change(Perturbation cause, Set<String> out, Set<String> in) {
        @Override
        public String toString() {
            return "%s, %s %d → %d : %s sort, %s entre".formatted(
                    cause.distribution(), cause.note(), cause.before(), cause.after(),
                    String.join(" et ", out), String.join(" et ", in));
        }
    }

    /**
     * Le resultat d'un profil. Deux effets sont distingues : NF-06 parle des
     * trois distributions recommandees, donc de l'ENSEMBLE. Un simple
     * changement d'ordre entre elles est compte a part.
     */
    private record Outcome(List<String> top3, List<Change> changes, int reorderings) {
    }

    private static List<DistributionCandidate> catalogue;
    private static List<Perturbation> perturbations;
    private static final Map<String, Outcome> OUTCOMES = new LinkedHashMap<>();

    @BeforeAll
    static void analyse() throws IOException {
        catalogue = readCatalogue();
        perturbations = perturb(catalogue);
        RepresentativeProfiles.ALL.forEach((id, profile) -> OUTCOMES.put(id, outcome(profile)));

        // ecrit ici et non dans un test : le rapport doit exister meme
        // quand un test echoue, c'est justement la qu'on en a besoin
        Files.createDirectories(REPORT.getParent());
        Files.writeString(REPORT, report());
    }

    // ---- les tests ----

    @ParameterizedTest(name = "{0} : {1} changement(s) du trio, {2} changement(s) d''ordre")
    @CsvSource({
            "P01,  5,  1",
            "P02,  4,  3",
            "P03,  0,  5",
            "P04,  0,  3",
            "P05,  0,  3",
            "P06,  2, 11",
            "P07,  1, 10",
            "P08,  1,  3",
            "P09,  3,  3",
            "P10, 10,  5",
            "P11,  3,  8",
            "P12,  4,  5",
            "P13,  0,  7",
            "P14,  4,  0",
            "P15,  0,  4",
            "P16,  3,  0",
            "P17,  0, 11",
            "P18,  1,  0",
            "P19,  6,  5",
            "P20,  0,  4"
    })
    void everyProfileMatchesTheDocumentedResult(String id, int expectedChanges, int expectedReorderings) {
        var outcome = OUTCOMES.get(id);

        assertThat(outcome.changes())
                .as("%s : perturbations qui changent le trio (voir %s et docs/mesures/nf-06.md)", id, REPORT)
                .hasSize(expectedChanges);
        assertThat(outcome.reorderings())
                .as("%s : perturbations qui changent seulement l'ordre", id)
                .isEqualTo(expectedReorderings);
    }

    @Test
    @DisplayName("Chaque note du catalogue est testee a -1 et a +1, sans sortir de l'echelle 1-5")
    void everyNoteIsPerturbedWithinTheScale() {
        // calcul independant de perturb() : deux essais par note, moins un
        // pour chaque note deja a une extremite (1 ne descend pas, 5 ne
        // monte pas)
        var notes = catalogue.stream()
                .flatMap(d -> Stream.concat(
                        Stream.of(d.difficultyLevel()),
                        d.useCaseWeights().values().stream()))
                .toList();
        long atTheEdge = notes.stream().filter(n -> n == 1 || n == 5).count();

        assertThat(perturbations).hasSize((int) (2 * notes.size() - atTheEdge));
        assertThat(perturbations).allSatisfy(p -> {
            assertThat(p.after()).isBetween(1, 5);
            assertThat(Math.abs(p.after() - p.before())).isEqualTo(1);
            // une seule distribution differe du vrai catalogue
            assertThat(p.catalogue()).filteredOn(d -> !catalogue.contains(d))
                    .extracting(DistributionCandidate::name)
                    .containsExactly(p.distribution());
        });
    }

    @Test
    @DisplayName("Le catalogue analyse est complet : cinq poids par distribution, Xubuntu legere")
    void catalogueIsReadCorrectly() {
        // garde-fou sur la lecture du json : un champ renomme donnerait
        // false ou une map vide, et l'analyse resterait verte pour rien
        assertThat(catalogue).isNotEmpty()
                .allSatisfy(d -> assertThat(d.useCaseWeights()).hasSize(5));
        assertThat(catalogue).filteredOn(DistributionCandidate::isLightweight)
                .extracting(DistributionCandidate::name).contains("Xubuntu");
    }

    // ---- l'analyse ----

    private static Outcome outcome(UserProfile profile) {
        var reference = top3(catalogue, profile);
        var changes = new ArrayList<Change>();
        int reorderings = 0;

        for (var p : perturbations) {
            var result = top3(p.catalogue(), profile);
            var out = minus(reference, result);
            if (!out.isEmpty()) {
                changes.add(new Change(p, out, minus(result, reference)));
            } else if (!result.equals(reference)) {
                reorderings++;
            }
        }
        return new Outcome(reference, changes, reorderings);
    }

    private static List<String> top3(List<DistributionCandidate> candidates, UserProfile profile) {
        return ScoringEngine.recommend(candidates, profile).results().stream()
                .map(s -> s.distribution().name())
                .toList();
    }

    private static Set<String> minus(List<String> from, List<String> removed) {
        var rest = new TreeSet<>(from);
        removed.forEach(rest::remove);
        return rest;
    }

    // toutes les notes attribuees a la main : la difficulte et les poids.
    // les faits (ram, pilotes, legerete) n'en font pas partie : ils sont
    // releves dans une source, pas juges (grille §5.5 et §5.6)
    private static List<Perturbation> perturb(List<DistributionCandidate> original) {
        var all = new ArrayList<Perturbation>();
        for (var d : original) {
            for (int delta : new int[] {-1, 1}) {
                int difficulty = d.difficultyLevel() + delta;
                if (isOnScale(difficulty)) {
                    all.add(new Perturbation(d.name(), DIFFICULTY, d.difficultyLevel(), difficulty,
                            replace(original, d, with(d, difficulty, d.useCaseWeights()))));
                }
                for (var code : new TreeSet<>(d.useCaseWeights().keySet())) {
                    int before = d.useCaseWeights().get(code);
                    if (isOnScale(before + delta)) {
                        var weights = new HashMap<>(d.useCaseWeights());
                        weights.put(code, before + delta);
                        all.add(new Perturbation(d.name(), code, before, before + delta,
                                replace(original, d, with(d, d.difficultyLevel(), weights))));
                    }
                }
            }
        }
        return all;
    }

    private static boolean isOnScale(int note) {
        return note >= ScoringEngine.WEIGHT_MIN && note <= ScoringEngine.WEIGHT_MAX;
    }

    // l'ordre de la liste est conserve : a score egal, c'est lui qui
    // departage (cahier §2.3). le changer fausserait la comparaison
    private static List<DistributionCandidate> replace(List<DistributionCandidate> list,
                                                       DistributionCandidate old, DistributionCandidate now) {
        return list.stream().map(d -> d == old ? now : d).toList();
    }

    private static DistributionCandidate with(DistributionCandidate d, int difficulty, Map<String, Integer> weights) {
        return new DistributionCandidate(d.id(), d.name(), d.minRamMb(), d.recommendedRamMb(),
                d.minStorageGb(), d.minCpuMhz(), d.minCpuCores(), difficulty,
                d.shipsProprietaryDrivers(), d.supports32bit(), d.isLightweight(), weights);
    }

    // ---- lecture et rapport ----

    private static List<DistributionCandidate> readCatalogue() throws IOException {
        if (!Files.exists(CATALOGUE)) {
            throw new AssertionError("catalogue de reference introuvable : " + CATALOGUE.toAbsolutePath().normalize()
                    + " (ce test se lance depuis recommendation-service, dans le depot complet)");
        }
        // le json porte aussi la version, la description et le bureau, dont
        // le moteur n'a pas l'usage
        var mapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        return List.of(mapper.readValue(Files.readString(CATALOGUE), DistributionCandidate[].class));
    }

    private static String report() {
        int trials = perturbations.size() * OUTCOMES.size();
        int changes = OUTCOMES.values().stream().mapToInt(o -> o.changes().size()).sum();
        int reorderings = OUTCOMES.values().stream().mapToInt(Outcome::reorderings).sum();
        long stable = OUTCOMES.values().stream().filter(o -> o.changes().isEmpty()).count();

        var text = new StringBuilder("# NF-06 : rapport de l'analyse de sensibilité\n\n");
        text.append("%d perturbations × %d profils = %d essais.\n".formatted(
                perturbations.size(), OUTCOMES.size(), trials));
        text.append("Trio modifié : %d. Ordre seul modifié : %d. Profils au trio toujours stable : %d.\n\n".formatted(
                changes, reorderings, stable));

        text.append("| Profil | Trio de référence | Trio modifié | Ordre seul modifié |\n|---|---|---|---|\n");
        OUTCOMES.forEach((id, o) -> text.append("| %s | %s | %d | %d |\n".formatted(
                id, String.join(", ", o.top3()), o.changes().size(), o.reorderings())));

        OUTCOMES.forEach((id, o) -> {
            text.append("\n## %s\n\n".formatted(id));
            if (o.changes().isEmpty()) {
                text.append("Aucune perturbation ne change le trio.\n");
            }
            o.changes().forEach(c -> text.append("- ").append(c).append("\n"));
        });
        return text.toString();
    }
}
