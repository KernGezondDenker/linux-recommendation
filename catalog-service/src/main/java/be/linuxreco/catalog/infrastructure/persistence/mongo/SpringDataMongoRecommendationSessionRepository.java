package be.linuxreco.catalog.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

// interface spring data pour les documents des sessions. le second
// parametre est String : il doit correspondre a l'@Id du document
public interface SpringDataMongoRecommendationSessionRepository
        extends MongoRepository<RecommendationSessionDocument, String> {
}
