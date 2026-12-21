-- =====================================================================
-- V7__ajouter_xubuntu.sql
--
-- Xubuntu, sixième distribution du catalogue (US #170, tâche #173) :
-- seule distribution légère sourcée en difficulté 1 (relevé, onglet
-- Sélection). Toutes les valeurs viennent du registre des attributions :
--
--   exigences matérielles : §1 (https://xubuntu.org/download/) ;
--                           8,6 Go de stockage arrondis à 9 ; les
--                           1,5 GHz double coeur sont une configuration
--                           recommandée, pas minimale -> NULL
--   pilotes, 32 bits      : §2 (option « logiciels tiers » du nouvel
--                           installateur Ubuntu -> fourni)
--   is_lightweight        : §2, « lightweight enough to run on
--                           moderately old machines » (https://xubuntu.org/)
--   difficulté            : §3, niveau 1 maintenu après double codage
--   poids                 : §4, GAMING et CREATIVE à 3 après le contrôle
--                           par double codage du 19/12/2026
--   pilote NVIDIA         : §5
--
-- L'id attendu est 6 (AUTO_INCREMENT après les cinq lignes de V2) : le
-- fichier mongo/donnees-de-reference.json l'écrit en dur, et
-- DonneesDeReferenceConcordanceTest vérifie que les deux concordent.
-- =====================================================================

INSERT INTO distribution (
    name, version, description, website_url, desktop_environment,
    min_ram_mb, recommended_ram_mb, min_storage_gb, recommended_storage_gb,
    min_cpu_mhz, min_cpu_cores,
    difficulty_level, ships_proprietary_drivers, supports_32bit,
    is_lightweight
) VALUES (
    'Xubuntu', '26.04.1',
    'Variante officielle d''Ubuntu avec le bureau Xfce, assez légère pour fonctionner sur des machines modestes ou anciennes.',
    'https://xubuntu.org/', 'Xfce',
    1024, 2048, 9, 20, NULL, NULL,
    1, TRUE, FALSE,
    TRUE
);


-- Les cinq poids, joints sur les NOMS et les CODES comme dans V2 : un
-- nom mal orthographié ne lèverait aucune erreur (le JOIN rendrait zéro
-- ligne), d'où le test xubuntu_porte_les_valeurs_du_registre.
INSERT INTO distribution_use_case (distribution_id, use_case_id, weight)
SELECT d.id, u.id, m.weight
FROM (
          SELECT 'Xubuntu' AS dn, 'OFFICE' AS uc, 4 AS weight
    UNION SELECT 'Xubuntu',       'GAMING',       3
    UNION SELECT 'Xubuntu',       'CREATIVE',     3
    UNION SELECT 'Xubuntu',       'DEVELOPMENT',  4
    UNION SELECT 'Xubuntu',       'EDUCATION',    3
) AS m
JOIN distribution d ON d.name = m.dn
JOIN use_case     u ON u.code = m.uc;


-- Pilote NVIDIA : seule application DISTRO_SPECIFIC, une ligne par
-- distribution depuis V2. Sans celle-ci, la table serait incomplète.
INSERT INTO application_availability (application_id, distribution_id, is_available, install_method)
SELECT a.id, d.id, TRUE, 'Option logiciels tiers de l''installateur, graphique'
FROM application a
CROSS JOIN distribution d
WHERE a.name = 'Pilote graphique NVIDIA proprietaire'
  AND d.name = 'Xubuntu';
