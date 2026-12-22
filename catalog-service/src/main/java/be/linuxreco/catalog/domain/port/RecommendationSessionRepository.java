package be.linuxreco.catalog.domain.port;

import be.linuxreco.catalog.domain.model.RecommendationSession;

/**
 * le port de l'historique des recommandations.
 *
 * le premier port qui ECRIT : les trois autres ne font que lire. aucune
 * methode de lecture, car aucune route ne lit encore les sessions.
 */
public interface RecommendationSessionRepository {

    /** POST /api/v1/sessions */
    void save(RecommendationSession session);
}
