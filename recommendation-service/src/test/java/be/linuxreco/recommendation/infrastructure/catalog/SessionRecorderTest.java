package be.linuxreco.recommendation.infrastructure.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import be.linuxreco.recommendation.domain.UserProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.web.client.ResourceAccessException;

// SessionRecorder seul, sans spring. l'executor est remplace par une
// lambda : chaque test choisit QUAND la tache s'execute, sans attente ni
// hasard
class SessionRecorderTest {

    private static final UserProfile PROFIL =
            new UserProfile(8192, 256, 2400, 4, false, true, 2, Set.of("OFFICE"), true);

    private final CatalogClient catalogClient = mock(CatalogClient.class);

    // le coeur de "sans bloquer" : record() rend la main alors que rien
    // n'est encore parti. un catalogue lent ne ralentit donc pas la reponse
    @Test
    void l_envoi_est_confie_a_l_executor_et_non_fait_sur_place() {
        List<Runnable> enAttente = new ArrayList<>();
        var recorder = new SessionRecorder(catalogClient, enAttente::add);

        recorder.record(PROFIL, 1L);

        verifyNoInteractions(catalogClient);
        assertThat(enAttente).hasSize(1);

        enAttente.getFirst().run();

        verify(catalogClient).saveSession(PROFIL, 1L);
    }

    @Test
    void un_catalogue_injoignable_ne_leve_pas_d_exception() {
        doThrow(new ResourceAccessException("Connection refused"))
                .when(catalogClient).saveSession(any(), any());
        var recorder = new SessionRecorder(catalogClient, Runnable::run);

        assertThatCode(() -> recorder.record(PROFIL, 1L)).doesNotThrowAnyException();
    }

    @Test
    void une_file_d_attente_pleine_ne_leve_pas_d_exception() {
        var recorder = new SessionRecorder(catalogClient, tache -> {
            throw new TaskRejectedException("file pleine");
        });

        assertThatCode(() -> recorder.record(PROFIL, 1L)).doesNotThrowAnyException();
        verifyNoInteractions(catalogClient);
    }
}
