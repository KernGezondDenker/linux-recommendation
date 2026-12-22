package be.linuxreco.catalog.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import be.linuxreco.catalog.domain.model.Distribution;
import be.linuxreco.catalog.domain.model.QuestionnaireAnswers;
import be.linuxreco.catalog.domain.model.RecommendationSession;
import be.linuxreco.catalog.domain.model.UseCase;
import be.linuxreco.catalog.domain.port.DistributionRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// les regles de l'historisation, sans spring ni base : les trois ports
// sont remplaces par des doubles
class SessionServiceTest {

    private static final long MINT = 1L;

    // ce que le service a "enregistre"
    private final List<RecommendationSession> enregistrees = new ArrayList<>();

    // rend un Optional vide pour tout identifiant non prevu
    private final DistributionRepository distributions = mock(DistributionRepository.class);

    private final SessionService service = new SessionService(
            enregistrees::add,
            distributions,
            () -> List.of(new UseCase(1, "OFFICE", "Bureautique"),
                    new UseCase(2, "GAMING", "Jeux vidéo")));

    // le contenu de la distribution n'importe pas ici, seule compte son
    // existence : un double evite de dependre de ses quinze champs
    @BeforeEach
    void mintExiste() {
        when(distributions.findById(MINT)).thenReturn(Optional.of(mock(Distribution.class)));
    }

    private static QuestionnaireAnswers reponses(String... usages) {
        return new QuestionnaireAnswers(8192, 256, 2400, 4, false, true, 2, Set.of(usages), true);
    }

    @Test
    void une_session_est_enregistree_avec_un_identifiant_et_une_date() {
        Instant avant = Instant.now();

        var session = service.save(reponses("OFFICE"), MINT);

        assertThat(enregistrees).containsExactly(session);
        assertThat(session.id()).isNotNull();
        // une seconde de marge : la date est tronquee a la seconde
        assertThat(session.createdAt()).isBetween(avant.minusSeconds(1), Instant.now());
        assertThat(session.recommendedDistributionId()).isEqualTo(MINT);
        assertThat(session.answers()).isEqualTo(reponses("OFFICE"));
    }

    @Test
    void deux_sessions_identiques_ont_deux_identifiants() {
        assertThat(service.save(reponses("OFFICE"), MINT).id())
                .isNotEqualTo(service.save(reponses("OFFICE"), MINT).id());
    }

    // RG-05 : le seul champ de texte libre ne laisse passer que les codes
    // du catalogue
    @Test
    void un_texte_qui_n_est_pas_un_cas_d_usage_n_est_pas_enregistre() {
        service.save(reponses("OFFICE", "Jean Dupont"), MINT);

        assertThat(enregistrees.getFirst().answers().selectedUseCases())
                .containsExactly("OFFICE");
    }

    @Test
    void une_distribution_inconnue_est_refusee_et_rien_n_est_enregistre() {
        assertThatThrownBy(() -> service.save(reponses("OFFICE"), 999L))
                .isInstanceOf(UnknownDistributionException.class);

        assertThat(enregistrees).isEmpty();
    }

    @Test
    void un_classement_vide_s_enregistre_sans_distribution() {
        service.save(reponses("OFFICE"), null);

        assertThat(enregistrees.getFirst().recommendedDistributionId()).isNull();
    }
}
