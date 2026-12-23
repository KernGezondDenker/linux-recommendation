-- =====================================================================
-- V11__ajouter_huit_distributions.sql
--
-- Le catalogue passe de six à quatorze distributions (US #181, tâche
-- #183) : la liste de l'onglet Sélection du relevé, sans openSUSE Leap,
-- arrêtée par la tâche #182 (cahier des charges §6.3).
--
-- Chaque valeur vient de docs/registre-des-attributions.md :
--   exigences matérielles : §1, NULL si l'éditeur ne publie rien
--   pilotes, 32 bits, légèreté : §2
--   difficulté : §3 (Debian à 4 : contrôle par double codage du 19/12)
--   poids : §4 (antiX recodée en jeu et en création)
--   pilote NVIDIA : §5
--
-- L'ordre des lignes fixe les identifiants (7 à 14), que
-- mongo/donnees-de-reference.json écrit en dur.
-- DonneesDeReferenceConcordanceTest vérifie que les deux concordent.
--
-- Les migrations précédentes ne sont pas modifiées : Flyway compare la
-- somme de contrôle de chaque fichier déjà appliqué, et refuserait de
-- démarrer.
-- =====================================================================

INSERT INTO distribution (
    name, version,
    description,
    website_url, desktop_environment,
    min_ram_mb, recommended_ram_mb, min_storage_gb, recommended_storage_gb, min_cpu_mhz, min_cpu_cores,
    difficulty_level, ships_proprietary_drivers, supports_32bit, is_lightweight
) VALUES
(
    'Ubuntu', '26.04.1',
    'Distribution grand public, livrée avec le bureau GNOME et une logithèque graphique. Son installateur peut ajouter les pilotes et les codecs.',
    'https://ubuntu.com/', 'GNOME',
    6144, NULL, 25, NULL, 2000, 2,
    1, TRUE, FALSE, FALSE
), (
    'MX Linux', '25',
    'Distribution stable fondée sur Debian, avec un bureau Xfce simple à configurer et ses propres outils graphiques.',
    'https://mxlinux.org/', 'Xfce',
    1024, 2048, 20, 35, NULL, NULL,
    2, FALSE, FALSE, FALSE
), (
    'Bazzite', '45',
    'Distribution orientée jeu, pour débutants comme pour passionnés, livrée avec Steam et Lutris déjà installés.',
    'https://bazzite.gg/', 'KDE Plasma ou GNOME',
    8192, NULL, 50, 120, 2000, 4,
    2, TRUE, FALSE, FALSE
), (
    'Manjaro', '26.1.0',
    'Dérivée d''Arch Linux qui vise à en rendre la puissance accessible à un plus large public.',
    'https://manjaro.org/', 'KDE Plasma, Xfce ou GNOME',
    NULL, 4096, NULL, 30, NULL, NULL,
    2, TRUE, FALSE, FALSE
), (
    'Debian', '13.8',
    'Distribution universelle et stable, sur laquelle beaucoup d''autres sont construites. Le bureau se choisit pendant l''installation.',
    'https://www.debian.org/', 'GNOME',
    1024, 2048, 10, NULL, 1000, NULL,
    4, FALSE, FALSE, FALSE
), (
    'antiX', '26',
    'Distribution rapide et légère fondée sur Debian, adaptée aux ordinateurs anciens comme récents, y compris en 32 bits.',
    'https://antixlinux.com/', 'IceWM',
    512, 1024, 10, NULL, NULL, NULL,
    3, FALSE, TRUE, TRUE
), (
    'Arch Linux', 'rolling',
    'Distribution en publication continue, que l''utilisateur compose lui-même à partir d''un système minimal.',
    'https://archlinux.org/', 'Au choix',
    512, NULL, 2, NULL, NULL, NULL,
    4, TRUE, FALSE, FALSE
), (
    'Gentoo', 'rolling',
    'Distribution compilée depuis les codes sources, que l''utilisateur assemble et optimise pour sa machine, y compris en 32 bits.',
    'https://www.gentoo.org/', 'Au choix',
    NULL, NULL, NULL, NULL, NULL, NULL,
    5, FALSE, TRUE, FALSE
);


-- Cinq poids par distribution, joints sur les NOMS et les CODES comme
-- dans V2. Un nom mal orthographié ne lèverait aucune erreur : le JOIN
-- rendrait zéro ligne, d'où le test chaque_distribution_a_ses_cinq_poids.
INSERT INTO distribution_use_case (distribution_id, use_case_id, weight)
SELECT d.id, u.id, m.weight
FROM (
          SELECT 'Ubuntu' AS dn, 'OFFICE' AS uc, 4 AS weight
    UNION SELECT 'Ubuntu',        'GAMING',      3
    UNION SELECT 'Ubuntu',        'CREATIVE',    4
    UNION SELECT 'Ubuntu',        'DEVELOPMENT', 4
    UNION SELECT 'Ubuntu',        'EDUCATION',   3

    UNION SELECT 'MX Linux',      'OFFICE',      4
    UNION SELECT 'MX Linux',      'GAMING',      3
    UNION SELECT 'MX Linux',      'CREATIVE',    3
    UNION SELECT 'MX Linux',      'DEVELOPMENT', 4
    UNION SELECT 'MX Linux',      'EDUCATION',   3

    UNION SELECT 'Bazzite',       'OFFICE',      4
    UNION SELECT 'Bazzite',       'GAMING',      5
    UNION SELECT 'Bazzite',       'CREATIVE',    3
    UNION SELECT 'Bazzite',       'DEVELOPMENT', 3
    UNION SELECT 'Bazzite',       'EDUCATION',   2

    UNION SELECT 'Manjaro',       'OFFICE',      4
    UNION SELECT 'Manjaro',       'GAMING',      4
    UNION SELECT 'Manjaro',       'CREATIVE',    4
    UNION SELECT 'Manjaro',       'DEVELOPMENT', 4
    UNION SELECT 'Manjaro',       'EDUCATION',   3

    UNION SELECT 'Debian',        'OFFICE',      4
    UNION SELECT 'Debian',        'GAMING',      3
    UNION SELECT 'Debian',        'CREATIVE',    3
    UNION SELECT 'Debian',        'DEVELOPMENT', 4
    UNION SELECT 'Debian',        'EDUCATION',   3

    UNION SELECT 'antiX',         'OFFICE',      3
    UNION SELECT 'antiX',         'GAMING',      3
    UNION SELECT 'antiX',         'CREATIVE',    3
    UNION SELECT 'antiX',         'DEVELOPMENT', 3
    UNION SELECT 'antiX',         'EDUCATION',   2

    UNION SELECT 'Arch Linux',    'OFFICE',      3
    UNION SELECT 'Arch Linux',    'GAMING',      3
    UNION SELECT 'Arch Linux',    'CREATIVE',    3
    UNION SELECT 'Arch Linux',    'DEVELOPMENT', 4
    UNION SELECT 'Arch Linux',    'EDUCATION',   2

    UNION SELECT 'Gentoo',        'OFFICE',      3
    UNION SELECT 'Gentoo',        'GAMING',      3
    UNION SELECT 'Gentoo',        'CREATIVE',    3
    UNION SELECT 'Gentoo',        'DEVELOPMENT', 4
    UNION SELECT 'Gentoo',        'EDUCATION',   2
) AS m
JOIN distribution d ON d.name = m.dn
JOIN use_case     u ON u.code = m.uc;


-- Pilote NVIDIA : seule application DISTRO_SPECIFIC, une ligne par
-- distribution depuis V2. V10 a renommé l'application avec ses accents.
INSERT INTO application_availability (application_id, distribution_id, is_available, install_method)
SELECT a.id, d.id, TRUE, m.method
FROM (
          SELECT 'Ubuntu' AS dn,
                 'Option logiciels tiers de l''installateur, graphique' AS method
    UNION SELECT 'MX Linux',
                 'Outil Nvidia driver installer des MX Tools, après l''installation'
    UNION SELECT 'Bazzite',
                 'Intégré à l''image à choisir au téléchargement selon la carte graphique'
    UNION SELECT 'Manjaro',
                 'Entrée de démarrage nonfree du support d''installation'
    UNION SELECT 'Debian',
                 'Dépôts contrib et non-free à activer, puis paquet à installer, en ligne de commande'
    UNION SELECT 'antiX',
                 'Outils ddm-mx ou smxi, après l''installation, en ligne de commande'
    UNION SELECT 'Arch Linux',
                 'Proposé par l''assistant d''installation archinstall'
    UNION SELECT 'Gentoo',
                 'Pilote compilé après l''installation, en ligne de commande'
) AS m
JOIN distribution d ON d.name = m.dn
CROSS JOIN application a
WHERE a.name = 'Pilote graphique NVIDIA propriétaire';
