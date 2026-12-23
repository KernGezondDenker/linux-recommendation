package be.linuxreco.catalog.infrastructure.persistence.jpa;

import be.linuxreco.catalog.infrastructure.persistence.ContratAdaptateursCatalogue;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

// le contrat commun, joue sur un vrai mysql 8.4 (Taiga #36, puis #143).
//
// tous les tests sont herites de ContratAdaptateursCatalogue. cette
// classe ne fait que choisir la base (le profil, donc les adaptateurs
// jpa, et le conteneur) et dire comment y relire une session.
//
// ce que les tests unitaires ne voient pas : le schema reel. flyway
// joue V1 a V11, puis hibernate compare chaque entite au schema obtenu
// (ddl-auto: validate). une coquille dans une migration, ou un champ
// java mal accorde a sa colonne, empeche le contexte de demarrer :
// tous les tests echouent.
//
// renommee depuis JpaDistributionRepositoryAdapterIntegrationTest :
// elle couvre maintenant les trois adaptateurs, comme son miroir mongo.
// le nom finit par "Test" pour que surefire la lance avec mvnw test ;
// docker doit donc etre demarre.
// les adaptateurs portent @Profile("mysql") : sans ce profil, ils
// n'existent pas
@ActiveProfiles("mysql")
// @ServiceConnection remplace l'url, l'utilisateur et le mot de passe
// de application.yml par ceux du conteneur
@Import(MySqlTestcontainersConfiguration.class)
class JpaRepositoryAdaptersIntegrationTest extends ContratAdaptateursCatalogue {

    @Autowired
    private JdbcTemplate jdbc;

    // du sql direct, sans passer par l'entite jpa
    @Override
    protected SessionEnBase lireSession(String id) {
        return jdbc.queryForObject("""
                SELECT created_at, answers, recommended_distro_id
                FROM recommendation_session WHERE id = ?
                """,
                (ligne, numero) -> new SessionEnBase(
                        ligne.getObject("created_at", LocalDateTime.class).toInstant(ZoneOffset.UTC),
                        ligne.getString("answers"),
                        ligne.getLong("recommended_distro_id")),
                id);
    }
}
