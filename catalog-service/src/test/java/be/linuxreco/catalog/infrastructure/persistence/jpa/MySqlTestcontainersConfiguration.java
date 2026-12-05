package be.linuxreco.catalog.infrastructure.persistence.jpa;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

// demarre un VRAI mysql dans docker, le temps des tests.
//
// meme version que docker-compose.yml et docker-compose.prod.yml
// (mysql:8.4) : tester sur une autre version ne prouverait rien pour
// la production. si la version change la-bas, elle change ici aussi.
//
// le conteneur est un BEAN spring, et non un champ static @Container :
// spring garde le contexte de test en cache et peut le reutiliser
// d'une classe a l'autre. un conteneur gere par junit serait arrete a
// la fin de la premiere classe, et la suivante se connecterait a une
// base disparue. les futurs tests des autres adaptateurs n'auront qu'a
// importer cette classe.
@TestConfiguration(proxyBeanMethods = false)
public class MySqlTestcontainersConfiguration {

    // @ServiceConnection : spring lit l'url jdbc, l'utilisateur et le
    // mot de passe directement dans le conteneur, et ils remplacent
    // ceux de application.yml. aucun identifiant ecrit en dur ici.
    @Bean
    @ServiceConnection
    MySQLContainer mysql() {
        return new MySQLContainer(DockerImageName.parse("mysql:8.4"));
    }
}