package be.linuxreco.catalog.infrastructure.persistence.mongo;

import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


// la forme DOCUMENT d'un logiciel.
//
// meme principe que DistributionDocument : record distinct du domaine
// et de l'entite jpa (regle 2 du §5.3), sans validation propre.
@Document(collection = "applications")
public record ApplicationDocument(

        @Id long id,

        String name,
        String category,

        // une CHAINE et non l'enum Availability, pour la meme raison
        // que dans ApplicationJpaEntity : c'est l'adaptateur qui
        // traduit, en un seul endroit identifiable. une valeur inconnue
        // en base y echoue bruyamment au lieu de passer inapercue
        String linuxAvailability,

        // l'auto-relation application_alternative de mysql devient une
        // liste d'IDENTIFIANTS dans le document. on reference au lieu
        // d'embarquer : une alternative est un logiciel a part entiere,
        // avec son propre document. la copier ici dupliquerait ses
        // donnees, et une correction de nom devrait etre faite a
        // plusieurs endroits.
        //
        // contraste voulu avec les poids de DistributionDocument : eux
        // n'existent pas sans leur distribution, donc on les embarque
        List<Long> alternativeIds
) {
}
