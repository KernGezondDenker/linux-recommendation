package be.linuxreco.catalog.infrastructure.persistence.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import be.linuxreco.catalog.domain.model.Application;
import be.linuxreco.catalog.domain.model.Distribution;
import be.linuxreco.catalog.domain.model.UseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

// test d'INTEGRATION des adaptateurs mongo et du chargeur (Taiga #140).
//
// le miroir de JpaDistributionRepositoryAdapterIntegrationTest : memes
// distributions, memes valeurs attendues (V3, V5), sur un vrai mongodb.
// si les deux tests passent, les deux bases repondent a l'identique :
// c'est la preuve automatisee du critere "base de donnees changeable
// sans impact sur l'application" (§5.3).
//
// le chargeur est importe comme un adaptateur : spring l'execute au
// demarrage du contexte, exactement comme en production. si le json
// contenait une faute de saisie, tous les tests echoueraient ici.
@DataMongoTest
// les adaptateurs portent @Profile("mongo") : sans ce profil, ils
// n'existent pas
@ActiveProfiles("mongo")
// @DataMongoTest ne charge que les documents et les interfaces spring
// data. nos classes @Repository et @Component doivent etre importees
@Import({MongoTestcontainersConfiguration.class,
         ChargeurDonneesReference.class,
         MongoDistributionRepositoryAdapter.class,
         MongoUseCaseRepositoryAdapter.class,
         MongoApplicationRepositoryAdapter.class})
class MongoRepositoryAdaptersIntegrationTest {

    @Autowired
    private MongoDistributionRepositoryAdapter adapter;

    @Autowired
    private MongoUseCaseRepositoryAdapter useCases;

    @Autowired
    private MongoApplicationRepositoryAdapter applications;

    @Autowired
    private ChargeurDonneesReference chargeur;

    // ---- partie 1 : les memes tests que cote jpa ----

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

    // une exigence non publiee par l'editeur reste NULL en base (§6.2) :
    // elle doit arriver null dans le domaine, et non 0.
    // mint ne publie plus de ram recommandee pour la 22.3 (V5)
    @Test
    void une_exigence_non_publiee_reste_null() {
        Distribution mint = parNom("Linux Mint");
        assertThat(mint.recommendedRamMb()).isNull();
        assertThat(mint.minRamMb()).isEqualTo(2048);
    }

    // miroir de V6/V7 cote json : isLightweight vaut true pour Xubuntu
    // seule (registre §2). si on en lit zero, le champ n'est pas branche
    // dans le mappeur ; si on en lit plusieurs, une valeur du json est
    // fausse (le test de concordance le dirait aussi, mais moins vite)
    @Test
    void seule_xubuntu_est_legere() {
        assertThat(adapter.findAll())
                .filteredOn(Distribution::isLightweight)
                .extracting(Distribution::name)
                .containsExactly("Xubuntu");
    }

    // meme forme que cote jpa : l'identifiant est relu par le nom, et
    // jamais ecrit en dur. le test reste ainsi valable meme si les
    // identifiants du json venaient a changer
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

    // ---- partie 2 : ce que mongo est seul a tester ----

    // les cinq codes sont la cle de jointure avec les poids des
    // distributions : un code manquant ou renomme ferait tomber le
    // score de ce cas a zero, sans aucune erreur
    @Test
    void charge_les_cinq_cas_d_usage() {
        assertThat(useCases.findAll())
                .extracting(UseCase::code)
                .containsExactlyInAnyOrder("OFFICE", "GAMING", "CREATIVE", "DEVELOPMENT", "EDUCATION");
    }

    // V4 a ajoute les accents aux libelles. on en verifie un pour
    // s'assurer que le json est bien lu en utf-8 de bout en bout
    @Test
    void les_libelles_gardent_leurs_accents() {
        assertThat(useCases.findAll())
                .extracting(UseCase::label)
                .contains("Jeux vidéo");
    }

    // les alternatives sont stockees comme une liste d'identifiants
    // dans le document : on verifie que l'adaptateur les resout bien
    // en applications completes, et pas seulement en ids
    @Test
    void findAlternatives_rend_gimp_et_krita_pour_photoshop() {
        Long id = applications.findAll().stream()
                .filter(a -> a.name().equals("Adobe Photoshop"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("application absente : Adobe Photoshop"))
                .id();

        assertThat(applications.findAlternatives(id))
                .extracting(Application::name)
                .containsExactlyInAnyOrder("GIMP", "Krita");
    }

    // un id inconnu ne doit pas lever d'exception : la liste vide
    // dit "pas d'alternative connue", comme cote mysql
    @Test
    void findAlternatives_rend_vide_pour_une_application_inconnue() {
        assertThat(applications.findAlternatives(999_999L)).isEmpty();
    }

    // le chargeur tourne a chaque demarrage du service. relance sur une
    // base deja remplie, il doit remplacer les documents (meme _id) et
    // non les dupliquer : sinon chaque redemarrage du conteneur
    // doublerait le catalogue et fausserait les recommandations
    @Test
    void relancer_le_chargeur_ne_duplique_rien() throws Exception {
        chargeur.run(null);

        assertThat(adapter.findAll()).hasSize(6);
        assertThat(useCases.findAll()).hasSize(5);
        assertThat(applications.findAll()).hasSize(10);
    }

}