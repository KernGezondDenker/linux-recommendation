package be.linuxreco.catalog.infrastructure.persistence.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import be.linuxreco.catalog.infrastructure.persistence.ContratAdaptateursCatalogue;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;

// le contrat commun, joue sur un vrai mongodb 7 (Taiga #140, puis #143).
//
// les tests communs sont herites de ContratAdaptateursCatalogue. cette
// classe choisit la base et garde le seul test propre a mongo : celui
// du chargeur, qui n'a pas d'equivalent cote mysql (flyway ne rejoue
// jamais une migration deja appliquee).
//
// le contexte complet demarre comme en production : le chargeur est un
// ApplicationRunner, spring l'execute avant le premier test. si le json
// contenait une faute de saisie, tous les tests echoueraient ici.
// les adaptateurs et le chargeur portent @Profile("mongo") : sans ce
// profil, ils n'existent pas
@ActiveProfiles("mongo")
// @ServiceConnection remplace spring.mongodb.uri de application-mongo.yml
@Import(MongoTestcontainersConfiguration.class)
class MongoRepositoryAdaptersIntegrationTest extends ContratAdaptateursCatalogue {

    @Autowired
    private ChargeurDonneesReference chargeur;

    @Autowired
    private MongoTemplate mongo;

    // le chargeur tourne a chaque demarrage du service. relance sur une
    // base deja remplie, il doit remplacer les documents (meme _id) et
    // non les dupliquer : sinon chaque redemarrage du conteneur
    // doublerait le catalogue et fausserait les recommandations
    @Test
    void relancer_le_chargeur_ne_duplique_rien() throws Exception {
        chargeur.run(null);

        assertThat(distributions.findAll()).hasSize(14);
        assertThat(useCases.findAll()).hasSize(5);
        assertThat(applications.findAll()).hasSize(40);
    }

    // le document brut, sans passer par RecommendationSessionDocument
    @Override
    protected SessionEnBase lireSession(String id) {
        Document session = mongo.getCollection("recommendation_sessions")
                .find(new Document("_id", id)).first();
        assertThat(session).as("session absente : " + id).isNotNull();

        return new SessionEnBase(
                session.getDate("createdAt").toInstant(),
                session.get("answers", Document.class).toJson(),
                session.getLong("recommendedDistributionId"));
    }
}
