package be.linuxreco.recommendation.infrastructure.catalog;

import be.linuxreco.recommendation.domain.UserProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Component;

// historise une recommandation, sans jamais gener le visiteur (#131).
//
// deux dangers, deux protections :
//   - catalog-service refuse ou ne repond pas -> l'erreur est attrapee
//     et journalisee, elle ne remonte pas
//   - catalog-service est LENT -> attraper les erreurs ne suffirait pas,
//     le visiteur attendrait quand meme. l'envoi se fait donc sur un
//     autre fil d'execution (thread), pendant que la reponse part
//
// contrepartie assumee : une session peut etre perdue (panne, ou service
// arrete avant l'envoi). l'historique sert a des statistiques, pas a
// une comptabilite
@Component
public class SessionRecorder {

    private static final Logger journal = LoggerFactory.getLogger(SessionRecorder.class);

    private final CatalogClient catalogClient;
    private final TaskExecutor executor;

    // executor : fourni par spring boot, regle dans application.yml
    // (spring.task.execution)
    public SessionRecorder(CatalogClient catalogClient, TaskExecutor executor) {
        this.catalogClient = catalogClient;
        this.executor = executor;
    }

    /** rend la main tout de suite et ne leve jamais d'exception. */
    public void record(UserProfile profile, Long recommendedDistributionId) {
        try {
            executor.execute(() -> send(profile, recommendedDistributionId));
        } catch (TaskRejectedException e) {
            // file d'attente pleine : on abandonne cette session plutot
            // que de remplir la memoire du service
            journal.warn("historisation abandonnee, file d'attente pleine");
        }
    }

    private void send(UserProfile profile, Long recommendedDistributionId) {
        try {
            catalogClient.saveSession(profile, recommendedDistributionId);
        } catch (RuntimeException e) {
            // warn et non error, et sans la trace complete : l'incident est
            // tolere, et il se repeterait a chaque visite pendant une panne
            journal.warn("historisation impossible : {}", e.toString());
        }
    }
}
