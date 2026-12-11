-- =====================================================================
-- V5__corriger_exigences_materielles.sql
--
-- Exigences matérielles, versions et pilote NVIDIA alignés sur le
-- relevé validé (docs/releve-des-distributions.xlsx, PR #52). Chaque
-- valeur provient de la documentation officielle du projet ; une valeur
-- non publiée vaut NULL. Voir docs/registre-des-attributions.md §1 et §5.
--
-- Linux Mint         : valeurs recommandées (4 Go / 100 Go) absentes
--                      des pages officielles de la 22.3 -> NULL.
-- Fedora Workstation : version 44 -> 45 ; la 45 publie un minimum
--                      (2 GHz double coeur, 4 Go, 15 Go) et une
--                      configuration recommandée (8 Go, 20 Go). V2
--                      portait à tort l'absence de RAM minimale.
-- Ubuntu Studio      : nombre de coeurs minimal non publié -> NULL ;
--                      difficulté 1 (décision d'équipe du 11/12, grille
--                      de codage §3 : aucun critère du niveau 2 vérifié).
-- Zorin OS Education : version 18.1 -> 18.2.
-- CachyOS            : version 260809 -> 261123.
-- Pilote NVIDIA sous Fedora : le dépôt RPM Fusion s'active depuis
--                      l'interface graphique, pas en ligne de commande.
--
-- V2 n'est pas modifiée : une migration appliquée ne change jamais.
-- =====================================================================

UPDATE distribution
SET recommended_ram_mb = NULL,
    recommended_storage_gb = NULL
WHERE name = 'Linux Mint';

UPDATE distribution
SET version                = '45',
    min_ram_mb             = 4096,
    recommended_ram_mb     = 8192,
    min_storage_gb         = 15,
    recommended_storage_gb = 20,
    min_cpu_mhz            = 2000,
    min_cpu_cores          = 2
WHERE name = 'Fedora Workstation';

UPDATE distribution
SET min_cpu_cores = NULL,
    difficulty_level = 1
WHERE name = 'Ubuntu Studio';

UPDATE distribution
SET version = '261123'
WHERE name = 'CachyOS';

UPDATE distribution
SET version = '18.2'
WHERE name = 'Zorin OS Education';

UPDATE application_availability
SET install_method = 'Depot tiers RPM Fusion a activer dans Logiciels, graphique'
WHERE distribution_id = (SELECT id FROM distribution WHERE name = 'Fedora Workstation')
  AND application_id  = (SELECT id FROM application WHERE name = 'Pilote graphique NVIDIA proprietaire');
