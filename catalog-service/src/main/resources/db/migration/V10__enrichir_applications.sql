-- =====================================================================
-- V10__enrichir_applications.sql
--
-- Le catalogue passe de 10 à 40 logiciels, pour que chaque cas d'usage
-- du questionnaire ait au moins un exemple parlant (US #124).
--
-- V2 n'est pas modifiée : Flyway compare la somme de contrôle de chaque
-- fichier déjà appliqué, et refuserait de démarrer.
--
-- Un UPDATE ou une jointure qui ne trouve aucune ligne ne lève aucune
-- erreur : un nom mal orthographié passerait en silence. Garde-fous :
-- DonneesDeReferenceConcordanceTest et
-- l_api_rend_les_logiciels_attendus (ContratAdaptateursCatalogue).
-- =====================================================================


-- ---------------------------------------------------------------------
-- Accents oubliés par V2 : l'écran des alternatives affiche ces libellés.
-- ---------------------------------------------------------------------
UPDATE application SET category = 'Vidéo' WHERE category = 'Video';
UPDATE application SET name = 'Pilote graphique NVIDIA propriétaire' WHERE name = 'Pilote graphique NVIDIA proprietaire';


-- ---------------------------------------------------------------------
-- Nouveaux logiciels. L'ordre des lignes fixe les identifiants (11 à
-- 40), que les données de référence de MongoDB reprennent.
-- ---------------------------------------------------------------------
INSERT INTO application (name, category, linux_availability) VALUES
    -- Logiciels sans version Linux : référencés pour proposer une
    -- alternative.
    ('Microsoft PowerPoint',    'Bureautique',   'NONE'),
    ('Microsoft Outlook',       'Bureautique',   'NONE'),
    ('Microsoft OneNote',       'Bureautique',   'NONE'),
    ('Adobe Acrobat',           'Bureautique',   'NONE'),
    ('Adobe Illustrator',       'Graphisme',     'NONE'),
    ('Adobe InDesign',          'Graphisme',     'NONE'),
    ('Adobe Lightroom Classic', 'Graphisme',     'NONE'),
    ('Adobe Audition',          'Audio',         'NONE'),
    ('FL Studio',               'Audio',         'NONE'),
    ('Notepad++',               'Développement', 'NONE'),
    ('Visual Studio',           'Développement', 'NONE'),
    ('AutoCAD',                 'Conception',    'NONE'),
    ('Age of Empires II',       'Jeux',          'NONE'),

    -- Aucune alternative, volontairement : l'écran doit savoir le dire.
    ('Valorant',                'Jeux',          'NONE'),

    -- Équivalents Linux, présents dans les dépôts des distributions.
    ('LibreOffice Impress',     'Bureautique',   'ALL_DISTROS'),
    ('Thunderbird',             'Bureautique',   'ALL_DISTROS'),
    ('Xournal++',               'Bureautique',   'ALL_DISTROS'),
    ('Okular',                  'Bureautique',   'ALL_DISTROS'),
    ('Inkscape',                'Graphisme',     'ALL_DISTROS'),
    ('Scribus',                 'Graphisme',     'ALL_DISTROS'),
    ('darktable',               'Graphisme',     'ALL_DISTROS'),
    ('Audacity',                'Audio',         'ALL_DISTROS'),
    ('LMMS',                    'Audio',         'ALL_DISTROS'),
    ('Kate',                    'Développement', 'ALL_DISTROS'),
    ('KDevelop',                'Développement', 'ALL_DISTROS'),
    ('LibreCAD',                'Conception',    'ALL_DISTROS'),
    ('0 A.D.',                  'Jeux',          'ALL_DISTROS'),

    -- Logiciels que l'utilisateur garde tels quels sous Linux.
    ('VLC',                     'Vidéo',         'ALL_DISTROS'),
    ('Firefox',                 'Navigation',    'ALL_DISTROS'),
    ('GCompris',                'Éducation',     'ALL_DISTROS');


-- ---------------------------------------------------------------------
-- Alternatives, reliées par leur nom : la base retrouve elle-même les
-- identifiants. Les deux logiciels de chaque paire doivent donc déjà
-- exister, d'où l'ordre des instructions.
-- ---------------------------------------------------------------------
INSERT INTO application_alternative (application_id, alternative_id, note)
SELECT src.id, alt.id, m.note
FROM (
          SELECT 'Microsoft PowerPoint' AS s, 'LibreOffice Impress' AS a,
                 'Ouvre les .pptx, mise en page et animations parfois altérées' AS note
    UNION SELECT 'Microsoft Outlook',       'Thunderbird',
                 'Courrier, agenda et contacts'
    UNION SELECT 'Microsoft OneNote',       'Xournal++',
                 'Notes manuscrites et annotation de PDF'
    UNION SELECT 'Adobe Acrobat',           'Okular',
                 'Lecture et annotation de PDF'
    UNION SELECT 'Adobe Illustrator',       'Inkscape',
                 'Dessin vectoriel, format natif SVG'
    UNION SELECT 'Adobe InDesign',          'Scribus',
                 'Mise en page ; fichiers .indd non pris en charge'
    UNION SELECT 'Adobe Lightroom Classic', 'darktable',
                 'Développement de photos RAW'
    UNION SELECT 'Adobe Audition',          'Audacity',
                 'Enregistrement et montage audio'
    UNION SELECT 'FL Studio',               'LMMS',
                 'Composition musicale'
    UNION SELECT 'Notepad++',               'Kate',
                 'Éditeur de texte avec coloration syntaxique'
    UNION SELECT 'Visual Studio',           'KDevelop',
                 'Orienté C, C++, Python et PHP'
    UNION SELECT 'AutoCAD',                 'LibreCAD',
                 'Dessin 2D uniquement'
    UNION SELECT 'Age of Empires II',       '0 A.D.',
                 'Autre jeu de stratégie en temps réel, libre et gratuit'
) AS m
JOIN application src ON src.name = m.s
JOIN application alt ON alt.name = m.a;
