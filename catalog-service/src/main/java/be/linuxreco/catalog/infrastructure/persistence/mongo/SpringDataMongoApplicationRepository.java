package be.linuxreco.catalog.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

// interface spring data pour les documents des logiciels.
//
// corps vide, la ou la version jpa ecrit une requete sql pour
// traverser l'auto-relation : ici, l'adaptateur lit alternativeIds
// puis appelle findAllById, fourni par MongoRepository.
public interface SpringDataMongoApplicationRepository
        extends MongoRepository<ApplicationDocument, Long> {
}