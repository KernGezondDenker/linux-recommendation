package be.linuxreco.recommendation.domain;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

// le vrai catalogue, pour les tests qui verifient des chiffres publies
// (SpecificationExampleTest et SensitivityAnalysisTest).
//
// c'est la reponse de GET /api/v1/distributions, verifiee par les tests de
// catalog-service sur mysql et sur mongo. la lire ici, plutot que de
// recopier les notes, evite de tester un catalogue perime : une migration
// qui change un resultat publie fait echouer ces tests.
// cout assume : ils ont besoin du depot complet, pas seulement de
// recommendation-service (c'est le cas en CI et sur nos postes)
final class ReferenceCatalogue {

    private static final Path FILE =
            Path.of("../catalog-service/src/test/resources/attendu/distributions.json");

    static List<DistributionCandidate> read() throws IOException {
        if (!Files.exists(FILE)) {
            throw new AssertionError("catalogue de reference introuvable : " + FILE.toAbsolutePath().normalize()
                    + " (ce test se lance depuis recommendation-service, dans le depot complet)");
        }
        // le json porte aussi la version, la description et le bureau, dont
        // le moteur n'a pas l'usage
        var mapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        return List.of(mapper.readValue(Files.readString(FILE), DistributionCandidate[].class));
    }

    private ReferenceCatalogue() {
    }
}
