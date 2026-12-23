package be.linuxreco.catalog.infrastructure.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// la forme RELATIONNELLE d'une session : la table recommendation_session
// existe depuis V1, aucune migration n'est necessaire.
//
// la seule entite que le service ECRIT : un constructeur remplit donc
// les champs, la ou les autres entites n'ont que des accesseurs
@Entity
@Table(name = "recommendation_session")
public class RecommendationSessionJpaEntity {

    // pas de @GeneratedValue : l'identifiant vient du domaine.
    // CHAR est ecrit explicitement car hibernate stockerait sinon un UUID
    // en BINARY(16) et refuserait la colonne CHAR(36) de V1
    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID id;

    // DATETIME ne retient aucun fuseau : par convention, l'heure est
    // toujours en UTC. c'est l'adaptateur qui convertit
    private LocalDateTime createdAt;

    // le texte json tel quel. avec SqlTypes.JSON, hibernate sait que la
    // colonne est de type JSON et non VARCHAR
    @JdbcTypeCode(SqlTypes.JSON)
    private String answers;

    @Column(name = "recommended_distro_id")
    private Long recommendedDistributionId;

    // requis par hibernate
    protected RecommendationSessionJpaEntity() {
    }

    RecommendationSessionJpaEntity(UUID id, LocalDateTime createdAt,
                                   String answers, Long recommendedDistributionId) {
        this.id = id;
        this.createdAt = createdAt;
        this.answers = answers;
        this.recommendedDistributionId = recommendedDistributionId;
    }
}
