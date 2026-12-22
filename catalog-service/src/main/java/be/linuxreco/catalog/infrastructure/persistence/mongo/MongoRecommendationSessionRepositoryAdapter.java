package be.linuxreco.catalog.infrastructure.persistence.mongo;

import be.linuxreco.catalog.domain.model.RecommendationSession;
import be.linuxreco.catalog.domain.port.RecommendationSessionRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

// l'adaptateur mongodb de l'historique, jumeau de
// JpaRecommendationSessionRepositoryAdapter
@Repository
@Profile("mongo")
public class MongoRecommendationSessionRepositoryAdapter implements RecommendationSessionRepository {

    private final SpringDataMongoRecommendationSessionRepository repository;

    public MongoRecommendationSessionRepositoryAdapter(
            SpringDataMongoRecommendationSessionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(RecommendationSession session) {
        // insert et non save : une session s'ajoute, elle ne remplace
        // jamais un document existant
        repository.insert(DocumentMapper.toDocument(session));
    }
}
