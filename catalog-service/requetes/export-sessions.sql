-- =====================================================================
-- export-sessions.sql : toutes les sessions, une ligne par session, pour
-- un tableur (US-08, #135). Commandes : docs/consulter-les-sessions.md
--
-- Aucun filtre de date, contrairement à bilan-sessions.sql : le tri se
-- fait dans le tableur. Les sessions de la mesure NF-01 y sont donc
-- (24/12/2026, de 00:15 à 00:33 UTC).
-- L'identifiant n'est pas exporté : tiré au hasard, il n'apprend rien.
-- =====================================================================

-- Voir bilan-sessions.sql : aucune écriture possible.
SET SESSION TRANSACTION READ ONLY;

SELECT s.created_at                                      AS date_utc,
       d.name                                            AS distribution,
       s.answers ->> '$.skillLevel'                      AS niveau,
       -- Triés : OFFICE GAMING et GAMING OFFICE sont le même choix, et
       -- le tableur doit pouvoir les regrouper.
       (SELECT GROUP_CONCAT(u.code ORDER BY u.code SEPARATOR ' ')
        FROM JSON_TABLE(s.answers, '$.selectedUseCases[*]'
                        COLUMNS (code VARCHAR(30) PATH '$')) AS u)
                                                         AS usages,
       s.answers ->> '$.prefersLightweight'              AS systeme_leger,
       s.answers ->> '$.ramMb'                           AS memoire_mo,
       s.answers ->> '$.storageGb'                       AS stockage_go,
       s.answers ->> '$.cpuMhz'                          AS processeur_mhz,
       s.answers ->> '$.cpuCores'                        AS coeurs,
       s.answers ->> '$.is32bitOnly'                     AS machine_32_bits,
       s.answers ->> '$.hasProprietaryGpu'               AS carte_nvidia
FROM recommendation_session s
LEFT JOIN distribution d ON d.id = s.recommended_distro_id
ORDER BY s.created_at;
