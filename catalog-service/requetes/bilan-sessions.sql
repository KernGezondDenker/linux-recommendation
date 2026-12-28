-- =====================================================================
-- bilan-sessions.sql : ce que le moteur recommande, en quatre tableaux
-- (US-08, #135). Commandes et lecture : docs/consulter-les-sessions.md
--
-- Ce fichier n'est PAS une migration : Flyway ne lit que
-- src/main/resources/db/migration. Il est lancé à la main par
-- l'administrateur, avec le client mysql du conteneur.
-- RequetesSessionsTest le joue sur un vrai MySQL : une migration qui
-- renommerait une colonne ferait échouer ce test.
-- =====================================================================

-- Le compte utilisé peut écrire : MySQL refusera toute écriture de la
-- connexion, même si une requête ajoutée ici par erreur le demandait.
SET SESSION TRANSACTION READ ONLY;

-- Début de la période, en UTC. À AVANCER après chaque changement de
-- notes ou de coefficients : une session ne dit pas avec quelle version
-- du moteur elle a été calculée, et mélanger deux versions fausserait
-- le bilan.
-- Valeur actuelle : mise en ligne de catalog-service 0.11.0, le 26/12/2026.
-- Sa migration V12 change trois notes de CachyOS : les sessions d'avant ont
-- été calculées avec les anciennes. Cette date écarte aussi la mesure NF-01
-- du 24/12/2026, dont les 1500 requêtes identiques ne sont pas des
-- visiteurs (docs/mesures/nf-01.md).
SET @depuis = '2026-12-26 23:25:00';

-- 1. Volume. "sans_distribution" : classement vide, ou distribution
-- retirée du catalogue depuis (ON DELETE SET NULL).
SELECT COUNT(*)                                          AS sessions,
       MIN(created_at)                                   AS premiere_utc,
       MAX(created_at)                                   AS derniere_utc,
       COUNT(*) - COUNT(recommended_distro_id)           AS sans_distribution
FROM recommendation_session
WHERE created_at >= @depuis;

-- 2. Distributions classées premières. On part de la table distribution
-- (LEFT JOIN) : celles qui ne sortent jamais apparaissent avec 0, et ce
-- sont elles qui interrogent le plus les notes.
-- La date est dans le ON et non dans un WHERE, qui les ferait
-- disparaître. NULLIF évite une division par zéro s'il n'y a rien.
SELECT d.name                                            AS distribution,
       COUNT(s.id)                                       AS fois_premiere,
       ROUND(100 * COUNT(s.id)
             / NULLIF(SUM(COUNT(s.id)) OVER (), 0), 1)   AS pourcentage
FROM distribution d
LEFT JOIN recommendation_session s
       ON s.recommended_distro_id = d.id
      AND s.created_at >= @depuis
GROUP BY d.id, d.name
ORDER BY fois_premiere DESC, d.name;

-- 3. Par usage coché. JSON_TABLE transforme la liste selectedUseCases en
-- lignes : une session à trois usages compte donc trois fois, une fois
-- par usage. Ne pas additionner ce tableau.
SELECT u.code                                            AS usage_coche,
       d.name                                            AS distribution,
       COUNT(*)                                          AS fois_premiere
FROM recommendation_session s
JOIN distribution d ON d.id = s.recommended_distro_id
JOIN JSON_TABLE(s.answers, '$.selectedUseCases[*]'
                COLUMNS (code VARCHAR(30) PATH '$'))  AS u
WHERE s.created_at >= @depuis
GROUP BY u.code, d.id, d.name
ORDER BY u.code, fois_premiere DESC, d.name;

-- 4. Par niveau déclaré, de 1 (débutant) à 5 (expert).
SELECT CAST(s.answers ->> '$.skillLevel' AS UNSIGNED)    AS niveau,
       d.name                                            AS distribution,
       COUNT(*)                                          AS fois_premiere
FROM recommendation_session s
JOIN distribution d ON d.id = s.recommended_distro_id
WHERE s.created_at >= @depuis
GROUP BY niveau, d.id, d.name
ORDER BY niveau, fois_premiere DESC, d.name;
