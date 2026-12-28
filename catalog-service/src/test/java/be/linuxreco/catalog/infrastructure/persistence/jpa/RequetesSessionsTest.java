package be.linuxreco.catalog.infrastructure.persistence.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import be.linuxreco.catalog.domain.model.Distribution;
import be.linuxreco.catalog.domain.model.QuestionnaireAnswers;
import be.linuxreco.catalog.domain.model.RecommendationSession;
import be.linuxreco.catalog.domain.port.DistributionRepository;
import be.linuxreco.catalog.domain.port.RecommendationSessionRepository;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.MountableFile;

// les requetes de l'administrateur (US-08, #135), jouees comme le dit
// docs/consulter-les-sessions.md : par le client mysql du conteneur.
//
// rien d'autre ne lit ces fichiers : sans ce test, un champ renomme dans
// QuestionnaireAnswers viderait une colonne sans aucune erreur.
//
// memes annotations que JpaRepositoryAdaptersIntegrationTest : spring
// reutilise son contexte, donc un seul conteneur mysql pour les deux.
// @AutoConfigureMockMvc ne sert qu'a cela
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("mysql")
@Import(MySqlTestcontainersConfiguration.class)
class RequetesSessionsTest {

    private static final Instant DANS_LA_PERIODE = Instant.parse("2026-12-27T10:00:00Z");

    // une minute avant la date @depuis du bilan : cette session a ete calculee
    // avec les anciennes notes de cachyos, le bilan ne doit pas la compter
    private static final Instant AVANT_LA_PERIODE = Instant.parse("2026-12-26T23:24:00Z");

    @Autowired
    private MySQLContainer mysql;

    @Autowired
    private RecommendationSessionRepository sessions;

    @Autowired
    private DistributionRepository distributions;

    @Autowired
    private JdbcTemplate jdbc;

    // la base est partagee avec l'autre classe, qui laisse ses sessions
    @BeforeEach
    void vider_les_sessions() {
        jdbc.update("DELETE FROM recommendation_session");
    }

    @Test
    void le_bilan_compte_les_sessions_de_la_periode() throws Exception {
        enregistrer(DANS_LA_PERIODE, "Linux Mint", 1, Set.of("OFFICE", "GAMING"));
        enregistrer(DANS_LA_PERIODE, "Linux Mint", 2, Set.of("OFFICE"));
        enregistrer(DANS_LA_PERIODE, "Gentoo", 5, Set.of("DEVELOPMENT"));
        enregistrer(DANS_LA_PERIODE, null, 3, Set.of());
        enregistrer(AVANT_LA_PERIODE, "CachyOS", 2, Set.of("OFFICE"));

        assertThat(jouer("bilan-sessions.sql").lines())
                // 1. volume : la session d'avant la periode n'est pas comptee
                .contains("4\t2026-12-27 10:00:00\t2026-12-27 10:00:00\t1")
                // 2. distributions, y compris celles jamais premieres
                .contains("Linux Mint\t2\t66.7", "Gentoo\t1\t33.3", "CachyOS\t0\t0.0")
                // 3. usages : une ligne par usage coche
                .contains("OFFICE\tLinux Mint\t2", "GAMING\tLinux Mint\t1",
                        "DEVELOPMENT\tGentoo\t1")
                // 4. niveaux
                .contains("1\tLinux Mint\t1", "2\tLinux Mint\t1", "5\tGentoo\t1");
    }

    // une base neuve ne doit pas provoquer de division par zero
    @Test
    void le_bilan_fonctionne_sans_aucune_session() throws Exception {
        assertThat(jouer("bilan-sessions.sql").lines())
                .contains("0\tNULL\tNULL\t0", "Linux Mint\t0\tNULL");
    }

    // la ligne entiere : un champ json renomme afficherait NULL
    @Test
    void l_export_donne_une_ligne_complete_par_session() throws Exception {
        enregistrer(AVANT_LA_PERIODE, "Linux Mint", 2, Set.of("OFFICE", "GAMING"));
        enregistrer(DANS_LA_PERIODE, null, 3, Set.of());

        assertThat(jouer("export-sessions.sql").lines()).containsExactly(
                "date_utc\tdistribution\tniveau\tusages\tsysteme_leger\tmemoire_mo"
                        + "\tstockage_go\tprocesseur_mhz\tcoeurs\tmachine_32_bits\tcarte_nvidia",
                "2026-12-26 23:24:00\tLinux Mint\t2\tGAMING OFFICE\ttrue\t8192"
                        + "\t256\t2400\t4\tfalse\ttrue",
                "2026-12-27 10:00:00\tNULL\t3\tNULL\ttrue\t8192"
                        + "\t256\t2400\t4\tfalse\ttrue");
    }

    // la premiere instruction de chaque fichier protege la base : on lui
    // ajoute une ecriture, mysql doit la refuser
    @Test
    void les_deux_fichiers_interdisent_toute_ecriture() throws Exception {
        for (String fichier : new String[] {"bilan-sessions.sql", "export-sessions.sql"}) {
            ExecResult resultat = lancer(fichier, "DELETE FROM recommendation_session;");

            assertThat(resultat.getExitCode()).as(fichier).isNotZero();
            assertThat(resultat.getStderr()).as(fichier).contains("READ ONLY transaction");
        }
    }

    private void enregistrer(Instant date, String distribution, int niveau, Set<String> usages) {
        // par l'adaptateur et non en sql : le json lu par les requetes est
        // celui que l'application ecrit vraiment
        sessions.save(new RecommendationSession(UUID.randomUUID(), date,
                new QuestionnaireAnswers(8192, 256, 2400, 4, false, true, niveau, usages, true),
                distribution == null ? null : idDe(distribution)));
    }

    private Long idDe(String nom) {
        return distributions.findAll().stream()
                .filter(d -> d.name().equals(nom))
                .map(Distribution::id)
                .findFirst()
                .orElseThrow(() -> new AssertionError("distribution absente : " + nom));
    }

    private String jouer(String fichier) throws Exception {
        ExecResult resultat = lancer(fichier, "");
        assertThat(resultat.getExitCode()).as(resultat.getStderr()).isZero();
        return resultat.getStdout();
    }

    // la commande de la documentation, avec les variables du conteneur.
    // maven lance les tests depuis catalog-service/, d'ou le chemin
    private ExecResult lancer(String fichier, String sqlAjoute) throws Exception {
        mysql.copyFileToContainer(
                MountableFile.forHostPath(Path.of("requetes", fichier)), "/tmp/" + fichier);
        return mysql.execInContainer("sh", "-c",
                "{ cat /tmp/" + fichier + "; echo '" + sqlAjoute + "'; }"
                        + " | MYSQL_PWD=$MYSQL_PASSWORD mysql -u$MYSQL_USER $MYSQL_DATABASE");
    }
}
