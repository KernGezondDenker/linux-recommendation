package be.linuxreco.catalog.infrastructure.persistence.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import be.linuxreco.catalog.domain.model.Distribution;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

// test d'INTEGRATION de l'adaptateur jpa des distributions (Taiga #36).
//
// ce que les tests unitaires ne voient pas : le schema reel. ici,
// flyway joue V1 a V7 sur un vrai mysql 8.4, puis hibernate compare
// chaque entite au schema obtenu (ddl-auto: validate). une coquille
// dans une migration, ou un champ java mal accorde a sa colonne,
// empeche le contexte de demarrer : tous les tests echouent.
//
// le nom finit par "Test" pour que surefire le lance avec mvnw test.
// docker doit donc etre demarre pour lancer les tests de ce service.
@DataJpaTest
// pas de base embarquee de substitution : on garde le vrai mysql
@AutoConfigureTestDatabase(replace = Replace.NONE)
// l'adaptateur porte @Profile("mysql") : sans ce profil, il n'existe pas
@ActiveProfiles("mysql")
// @DataJpaTest ne charge que les entites et les interfaces spring data.
// l'adaptateur (une classe @Repository ecrite par nous) et le conteneur
// doivent donc etre importes explicitement
@Import({MySqlTestcontainersConfiguration.class,
         JpaDistributionRepositoryAdapter.class})
class JpaDistributionRepositoryAdapterIntegrationTest {

    @Autowired
    private JpaDistributionRepositoryAdapter adapter;

    // V2 insere cinq distributions, V7 ajoute Xubuntu
    @Test
    void charge_les_six_distributions_de_reference() {
        assertThat(adapter.findAll())
                .extracting(Distribution::name)
                .containsExactlyInAnyOrder("Linux Mint", "Ubuntu Studio",
                        "Fedora Workstation", "CachyOS", "Zorin OS Education",
                        "Xubuntu");
    }

    // la jointure distribution_use_case / use_case de
    // findAllUseCaseWeights() doit rendre les cinq axes de chacune
    @Test
    void chaque_distribution_a_ses_cinq_poids() {
        assertThat(adapter.findAll())
                .allSatisfy(d -> assertThat(d.useCaseWeights())
                        .containsOnlyKeys("OFFICE", "GAMING", "CREATIVE",
                                "DEVELOPMENT", "EDUCATION"));
    }

    // V2 donnait EDUCATION = 2 a Mint et Fedora ; V3 les a recodes.
    // si on lit encore 2, les migrations n'ont pas toutes ete jouees
    @Test
    void les_poids_refletent_la_migration_v3() {
        assertThat(parNom("Linux Mint").useCaseWeights())
                .containsEntry("EDUCATION", 4);
        assertThat(parNom("Fedora Workstation").useCaseWeights())
                .containsEntry("EDUCATION", 3);
    }

        // V5 aligne les exigences et les versions sur le releve (PR #52).
    // si on lit encore les valeurs de V2, un UPDATE n'a touche aucune
    // ligne (nom mal orthographie dans le WHERE), sans erreur de flyway
    @Test
    void les_exigences_refletent_la_migration_v5() {
        Distribution fedora = parNom("Fedora Workstation");
        assertThat(fedora.version()).isEqualTo("45");
        assertThat(fedora.minRamMb()).isEqualTo(4096);
        assertThat(fedora.recommendedRamMb()).isEqualTo(8192);
        assertThat(fedora.minStorageGb()).isEqualTo(15);
        assertThat(fedora.minCpuMhz()).isEqualTo(2000);
        assertThat(fedora.minCpuCores()).isEqualTo(2);

        Distribution studio = parNom("Ubuntu Studio");
        assertThat(studio.minCpuCores()).isNull();
        assertThat(studio.difficultyLevel()).isEqualTo(1);

        assertThat(parNom("Zorin OS Education").version()).isEqualTo("18.2");
        assertThat(parNom("CachyOS").version()).isEqualTo("261123");
    }

    // V7 insere Xubuntu. si ses poids manquent, le JOIN sur les noms n'a
    // touche aucune ligne (nom mal orthographie), sans erreur de flyway.
    // valeurs : registre des attributions §1 a §4 (GAMING et CREATIVE a 3
    // apres le controle par double codage du 19/12/2026)
    @Test
    void xubuntu_porte_les_valeurs_du_registre() {
        Distribution xubuntu = parNom("Xubuntu");
        assertThat(xubuntu.useCaseWeights()).containsExactlyInAnyOrderEntriesOf(Map.of(
                "OFFICE", 4, "GAMING", 3, "CREATIVE", 3,
                "DEVELOPMENT", 4, "EDUCATION", 3));
        assertThat(xubuntu.difficultyLevel()).isEqualTo(1);
        assertThat(xubuntu.minRamMb()).isEqualTo(1024);
        assertThat(xubuntu.minStorageGb()).isEqualTo(9);
        // 1,5 GHz double coeur = configuration recommandee, pas minimale
        assertThat(xubuntu.minCpuMhz()).isNull();
        assertThat(xubuntu.minCpuCores()).isNull();
        assertThat(xubuntu.shipsProprietaryDrivers()).isTrue();
    }

    // V6 ajoute is_lightweight (FALSE par defaut), V7 la met a TRUE pour
    // Xubuntu (registre §2). une seule distribution legere : si on en
    // lit zero, le champ n'est pas branche ; si on en lit six, c'est le
    // DEFAULT qui a ete pris pour la valeur de Xubuntu
    @Test
    void seule_xubuntu_est_legere() {
        assertThat(adapter.findAll())
                .filteredOn(Distribution::isLightweight)
                .extracting(Distribution::name)
                .containsExactly("Xubuntu");
    }

    // une exigence non publiee par l'editeur reste NULL en base (§6.2) :
    // elle doit arriver null dans le domaine, et non 0.
    // mint ne publie plus de ram recommandee pour la 22.3 (V5)
    @Test
    void une_exigence_non_publiee_reste_null() {
        Distribution mint = parNom("Linux Mint");
        assertThat(mint.recommendedRamMb()).isNull();
        assertThat(mint.minRamMb()).isEqualTo(2048);
    }

    // l'identifiant est lu en base, jamais ecrit en dur : il vient de
    // l'AUTO_INCREMENT, dont on ne doit pas presumer les valeurs
    @Test
    void findById_rend_la_distribution_avec_ses_poids() {
        Long id = parNom("CachyOS").id();

        assertThat(adapter.findById(id)).hasValueSatisfying(d -> {
            assertThat(d.name()).isEqualTo("CachyOS");
            assertThat(d.useCaseWeights()).containsEntry("GAMING", 5);
        });
    }

    // l'absence doit traverser l'adaptateur comme un Optional vide
    @Test
    void findById_rend_vide_pour_un_identifiant_inconnu() {
        assertThat(adapter.findById(999_999L)).isEmpty();
    }

    private Distribution parNom(String nom) {
        return adapter.findAll().stream()
                .filter(d -> d.name().equals(nom))
                .findFirst()
                .orElseThrow(() -> new AssertionError("distribution absente : " + nom));
    }
}