package be.linuxreco.catalog.infrastructure.persistence.jpa;

import be.linuxreco.catalog.domain.model.RecommendationSession;
import be.linuxreco.catalog.domain.port.RecommendationSessionRepository;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

// l'adaptateur jpa de l'historique. meme forme que les autres, mais la
// traduction va dans l'autre sens : du domaine vers l'entite
@Repository
@Profile("mysql")
public class JpaRecommendationSessionRepositoryAdapter implements RecommendationSessionRepository {

    private final SpringDataRecommendationSessionRepository jpaRepository;
    private final JsonMapper jsonMapper;

    // jsonMapper : celui de spring, deja utilise pour les reponses http
    public JpaRecommendationSessionRepositoryAdapter(
            SpringDataRecommendationSessionRepository jpaRepository, JsonMapper jsonMapper) {
        this.jpaRepository = jpaRepository;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void save(RecommendationSession session) {
        jpaRepository.save(toEntity(session));
    }

    private RecommendationSessionJpaEntity toEntity(RecommendationSession s) {
        return new RecommendationSessionJpaEntity(
                s.id(),
                LocalDateTime.ofInstant(s.createdAt(), ZoneOffset.UTC),
                jsonMapper.writeValueAsString(s.answers()),
                s.recommendedDistributionId());
    }
}
