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
// mongo:7 comme annonce au §5.1 du cahier. le jour ou un service mongo
// entre dans docker-compose.yml (demonstration #141), sa version doit
// etre la meme qu'ici : tester sur une autre version ne prouverait
// rien pour la production.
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