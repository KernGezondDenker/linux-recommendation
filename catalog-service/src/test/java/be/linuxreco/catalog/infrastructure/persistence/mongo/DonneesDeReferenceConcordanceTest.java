package be.linuxreco.catalog.infrastructure.persistence.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import be.linuxreco.catalog.domain.model.Application;
import be.linuxreco.catalog.infrastructure.persistence.jpa.JpaApplicationRepositoryAdapter;
import be.linuxreco.catalog.infrastructure.persistence.jpa.JpaDistributionRepositoryAdapter;
import be.linuxreco.catalog.infrastructure.persistence.jpa.JpaUseCaseRepositoryAdapter;
import be.linuxreco.catalog.infrastructure.persistence.jpa.MySqlTestcontainersConfiguration;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

// verifie que le json de mongo et les migrations flyway decrivent le
// MEME catalogue (promis par l'en-tete de ChargeurDonneesReference).
//
// sans lui, une migration V6 livree sans sa contrepartie json ferait
// diverger mysql et mongo en silence : la bascule de profil changerait
// les recommandations sans qu'aucun test ne casse.
//
// un seul conteneur : flyway remplit mysql, le json est relu par le
// chargeur lui-meme. mongo ne fait que stocker ce json, ce que
// MongoRepositoryAdaptersIntegrationTest prouve deja. on compare des
// objets du DOMAINE : ce sont des records, l'egalite porte sur tous
// les champs, ids compris (ce qui verifie aussi l'hypothese
// AUTO_INCREMENT des _id du json)
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ActiveProfiles("mysql")
// le conteneur mysql et les trois ADAPTATEURS jpa : ce sont eux que
// l'application utilise en profil mysql. le chargeur n'est pas importe,
// lire() est static et le chargeur exigerait les repositories mongo
@Import({MySqlTestcontainersConfiguration.class,
         JpaUseCaseRepositoryAdapter.class,
         JpaDistributionRepositoryAdapter.class,
         JpaApplicationRepositoryAdapter.class})
class DonneesDeReferenceConcordanceTest {

    // des adaptateurs et non les interfaces spring data : ces dernieres
    // rendent des entites jpa, alors qu'on compare des objets du domaine
    @Autowired
    private JpaUseCaseRepositoryAdapter useCases;

    @Autowired
    private JpaDistributionRepositoryAdapter distributions;

    @Autowired
    private JpaApplicationRepositoryAdapter applications;

    private ChargeurDonneesReference.DonneesDeReference json;

    @BeforeEach
    void lireLeJson() throws IOException {
        json = ChargeurDonneesReference.lire();
    }

    // chaque document passe par DocumentMapper, comme dans l'adaptateur
    // mongo : les deux cotes arrivent ainsi sous la meme forme
    @Test
    void memes_cas_d_usage() {
        assertThat(useCases.findAll()).containsExactlyInAnyOrderElementsOf(
                json.useCases().stream().map(DocumentMapper::toDomain).toList());
    }

    @Test
    void memes_distributions() {
        assertThat(distributions.findAll()).containsExactlyInAnyOrderElementsOf(
                json.distributions().stream().map(DocumentMapper::toDomain).toList());
    }

    @Test
    void memes_applications() {
        assertThat(applications.findAll()).containsExactlyInAnyOrderElementsOf(
                json.applications().stream().map(DocumentMapper::toDomain).toList());
    }

    // les alternatives ne font pas partie du record Application : elles
    // ne sont visibles qu'a travers findAlternatives. on les verifie
    // donc une par une, pour chaque application du json, y compris
    // celles qui n'en ont aucune (la liste vide doit concorder aussi)
    @Test
    void memes_alternatives() {
        // index id -> application du domaine, pour traduire les ids
        // de alternativeIds en objets comparables
        Map<Long, Application> parId = json.applications().stream()
                .map(DocumentMapper::toDomain)
                .collect(Collectors.toMap(Application::id, Function.identity()));

        for (ApplicationDocument doc : json.applications()) {
            List<Application> attendues = doc.alternativeIds().stream()
                    .map(parId::get)
                    .toList();

            // .as nomme l'application fautive dans le message d'echec,
            // sinon on saurait seulement qu'une application a diverge
            assertThat(applications.findAlternatives(doc.id()))
                    .as("alternatives de %s", doc.name())
                    .containsExactlyInAnyOrderElementsOf(attendues);
        }
    }
}