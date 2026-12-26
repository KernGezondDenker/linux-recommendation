package be.linuxreco.catalog.domain.port;

import be.linuxreco.catalog.domain.model.RecommendationSession;

/**
 * le port de l'historique des recommandations.
 *
 * le premier port qui ECRIT : les trois autres ne font que lire. aucune
 * methode de lecture : l'administrateur lit les sessions par des requetes
 * sql, hors de l'application (US-08, docs/consulter-les-sessions.md).
 */
public interface RecommendationSessionRepository {

    /** POST /api/v1/sessions */
    void save(RecommendationSession session);
}
