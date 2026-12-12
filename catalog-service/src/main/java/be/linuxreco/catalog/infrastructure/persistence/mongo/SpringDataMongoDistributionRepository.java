package be.linuxreco.catalog.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

// interface spring data pour les documents des distributions.
//
// meme role que SpringDataDistributionRepository cote jpa : on
// declare, spring genere l'implementation au demarrage. ce n'est PAS
// le port du domaine, mais un detail d'infrastructure confine a ce
// paquetage (ArchitectureHexagonaleTest le verifie).
//
// corps vide, la ou la version jpa a besoin d'une requete sql pour
// les poids : ici ils sont embarques dans le document, findAll suffit.
//
// le prefixe "Mongo" evite un conflit de nom de bean avec l'interface
// jpa du meme role : spring nomme les beans d'apres la classe.
public interface SpringDataMongoDistributionRepository
        extends MongoRepository<DistributionDocument, Long> {
}