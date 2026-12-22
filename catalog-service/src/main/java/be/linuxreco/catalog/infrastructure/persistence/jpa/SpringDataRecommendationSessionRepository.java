package be.linuxreco.catalog.infrastructure.persistence.jpa;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

// interface spring data : spring genere l'implementation au demarrage.
// corps vide : save() est fourni par JpaRepository
public interface SpringDataRecommendationSessionRepository
        extends JpaRepository<RecommendationSessionJpaEntity, UUID> {
}
