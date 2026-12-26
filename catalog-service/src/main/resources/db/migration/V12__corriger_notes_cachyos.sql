-- =====================================================================
-- V12__corriger_notes_cachyos.sql
--
-- Trois notes de CachyOS revues (registre des attributions §3 et §4,
-- tâches #217 et #218) :
--
--   difficulté : 3 -> 4. L'installateur fait choisir l'environnement de
--                bureau, critère du niveau 4 (grille §3), comme Debian.
--   EDUCATION  : 1 -> 3. GCompris est dans les dépôts : l'usage n'est
--                pas « impraticable ». Même note que Debian, Xubuntu et
--                Fedora, dans la même situation.
--   GAMING     : 5 -> 4. Les paquets de jeu s'ajoutent après
--                l'installation, et le jeu n'est qu'un des usages
--                annoncés : pas une « cible explicite » (grille §4.5).
--
-- V2 n'est pas modifiée : Flyway compare la somme de contrôle de chaque
-- fichier déjà appliqué, et refuserait de démarrer.
--
-- Un UPDATE qui ne trouve aucune ligne ne lève aucune erreur : le test
-- les_notes_de_cachyos_refletent_la_migration_v12
-- (ContratAdaptateursCatalogue) sert de garde-fou.
-- =====================================================================

UPDATE distribution
SET difficulty_level = 4
WHERE name = 'CachyOS';

UPDATE distribution_use_case
SET weight = 3
WHERE distribution_id = (SELECT id FROM distribution WHERE name = 'CachyOS')
  AND use_case_id     = (SELECT id FROM use_case WHERE code = 'EDUCATION');

UPDATE distribution_use_case
SET weight = 4
WHERE distribution_id = (SELECT id FROM distribution WHERE name = 'CachyOS')
  AND use_case_id     = (SELECT id FROM use_case WHERE code = 'GAMING');