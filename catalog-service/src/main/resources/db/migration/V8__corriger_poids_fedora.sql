-- =====================================================================
-- V8__corriger_poids_fedora.sql
--
-- Poids de Fedora Workstation alignés sur le contrôle par double codage
-- du 19/12/2026 (grille de codage §5.3, registre des attributions §4,
-- tâche #198, suite de #173) :
--
--   GAMING   : 4 -> 3. Steam et le pilote NVIDIA demandent l'activation
--              de dépôts tiers (RPM Fusion) : « adapté moyennant
--              configuration » (grille §4, note 3).
--   CREATIVE : 2 -> 3. Valeur du relevé vérifié, que V2 avait mal
--              transcrite, comme EDUCATION avant V3.
--
-- V2 n'est pas modifiée : une migration appliquée ne change jamais.
-- Flyway compare la somme de contrôle de chaque fichier à celle qu'il a
-- enregistrée, et refuserait de démarrer.
--
-- Les lignes sont retrouvées par le nom et le code, et non par l'id :
-- le fichier reste lisible et ne dépend pas de l'ordre d'insertion.
-- Revers : un UPDATE qui ne trouve aucune ligne ne lève aucune erreur,
-- un nom mal orthographié passerait donc en silence. Le test
-- les_poids_refletent_la_migration_v8 (ContratAdaptateursCatalogue)
-- sert de garde-fou.
-- =====================================================================

UPDATE distribution_use_case
SET weight = 3
WHERE distribution_id = (SELECT id FROM distribution WHERE name = 'Fedora Workstation')
  AND use_case_id     = (SELECT id FROM use_case     WHERE code = 'GAMING');

UPDATE distribution_use_case
SET weight = 3
WHERE distribution_id = (SELECT id FROM distribution WHERE name = 'Fedora Workstation')
  AND use_case_id     = (SELECT id FROM use_case     WHERE code = 'CREATIVE');
