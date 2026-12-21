package be.linuxreco.catalog.infrastructure.persistence.mongo;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

// demarre un VRAI mongodb dans docker, le temps des tests.
//
// jumeau de MySqlTestcontainersConfiguration, pour les memes raisons :
// un bean spring plutot qu'un champ static @Container, pour que le
// contexte de test mis en cache retrouve son conteneur d'une classe a
// l'autre.
//
// mongo:7 comme annonce au §5.1 du cahier, et comme le service mongo
// de docker-compose.yml (#142). si la version change la-bas, elle
// change ici aussi : tester sur une autre version que celle de la
// demonstration ne prouverait rien pour elle.
@TestConfiguration(proxyBeanMethods = false)
public class MongoTestcontainersConfiguration {

    // @ServiceConnection : spring lit l'adresse du conteneur et remplace
    // spring.mongodb.uri de application-mongo.yml. aucune adresse en dur
    @Bean
    @ServiceConnection
    MongoDBContainer mongoDbContainer() {
        return new MongoDBContainer(DockerImageName.parse("mongo:7"));
    }
}