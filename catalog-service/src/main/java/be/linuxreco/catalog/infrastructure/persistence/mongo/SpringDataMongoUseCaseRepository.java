package be.linuxreco.catalog.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

// interface spring data pour les documents des cas d'usage.
//
// le second parametre de type est Integer et non Long : il doit
// correspondre a l'@Id de UseCaseDocument. une erreur ici compile,
// mais casse findById a l'execution.
public interface SpringDataMongoUseCaseRepository
        extends MongoRepository<UseCaseDocument, Integer> {
}