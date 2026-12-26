-- =====================================================================
-- V13__corriger_libelles_pilote_nvidia.sql
--
-- Quatre libellés d'install_method revus pour le pilote NVIDIA, après
-- lecture des pages officielles (registre des attributions §5, #219) :
--
--   Ubuntu Studio : le pilote se coche dans l'installateur. L'ancien
--                   libellé décrivait un outil d'après installation, en
--                   contradiction avec ships_proprietary_drivers = TRUE
--                   (grille §5.5).
--   CachyOS       : l'outil chwd détecte la carte et installe le pilote.
--                   « Proposé » laissait croire à un choix.
--   Manjaro       : l'entrée de démarrage s'appelle désormais « Boot
--                   with proprietary drivers », et non plus « nonfree ».
--   antiX         : la FAQ conseille d'abord une application graphique ;
--                   « en ligne de commande » était donc faux.
--
-- Seul le texte change : aucune note, aucun booléen. Le moteur ne lit
-- pas install_method, donc le classement ne bouge pas.
--
-- V2 et V11 ne sont pas modifiées : Flyway compare la somme de contrôle
-- de chaque fichier déjà appliqué, et refuserait de démarrer.
--
-- Un UPDATE qui ne trouve aucune ligne ne lève aucune erreur : le test
-- les_libelles_du_pilote_nvidia_refletent_la_migration_v13
-- (JpaRepositoryAdaptersIntegrationTest) sert de garde-fou.
--
-- Le nom de l'application porte ses accents depuis V10.
-- =====================================================================

UPDATE application_availability
SET install_method = 'Option logiciels tiers de l''installateur, graphique'
WHERE distribution_id = (SELECT id FROM distribution WHERE name = 'Ubuntu Studio')
  AND application_id  = (SELECT id FROM application WHERE name = 'Pilote graphique NVIDIA propriétaire');

UPDATE application_availability
SET install_method = 'Installé automatiquement par l''installateur, selon la carte détectée'
WHERE distribution_id = (SELECT id FROM distribution WHERE name = 'CachyOS')
  AND application_id  = (SELECT id FROM application WHERE name = 'Pilote graphique NVIDIA propriétaire');

UPDATE application_availability
SET install_method = 'Entrée de démarrage « proprietary drivers » du support d''installation'
WHERE distribution_id = (SELECT id FROM distribution WHERE name = 'Manjaro')
  AND application_id  = (SELECT id FROM application WHERE name = 'Pilote graphique NVIDIA propriétaire');

UPDATE application_availability
SET install_method = 'Application du centre de contrôle ou outils smxi, après l''installation'
WHERE distribution_id = (SELECT id FROM distribution WHERE name = 'antiX')
  AND application_id  = (SELECT id FROM application WHERE name = 'Pilote graphique NVIDIA propriétaire');
