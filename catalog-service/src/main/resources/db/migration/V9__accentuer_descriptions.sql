-- =====================================================================
-- V9__accentuer_descriptions.sql
--
-- Descriptions des cinq distributions de V2, saisies sans accents. La
-- fiche descriptive (F5) les affiche pour la première fois : jusqu'ici,
-- aucun écran ne les montrait. Seuls les accents changent, pas le sens.
--
-- Xubuntu n'est pas concernée : V7 l'a insérée avec ses accents.
--
-- V2 n'est pas modifiée : Flyway compare la somme de contrôle de chaque
-- fichier déjà appliqué, et refuserait de démarrer.
--
-- Un UPDATE qui ne trouve aucune ligne ne lève aucune erreur : un nom
-- mal orthographié passerait en silence. Garde-fous :
-- memes_distributions (DonneesDeReferenceConcordanceTest) et
-- l_api_rend_les_distributions_attendues (ContratAdaptateursCatalogue).
-- =====================================================================

UPDATE distribution SET description = 'Système conçu pour fonctionner immédiatement, livré avec les applications dont la plupart des gens ont besoin.' WHERE name = 'Linux Mint';
UPDATE distribution SET description = 'Système destiné aux créatifs : production audio, production vidéo, graphisme, photographie et publication assistée par ordinateur.' WHERE name = 'Ubuntu Studio';
UPDATE distribution SET description = 'Bureau Arch Linux entièrement optimisé : paquets compilés pour le processeur, noyau ajusté, environnement de bureau au choix.' WHERE name = 'CachyOS';
UPDATE distribution SET description = 'Bureau GNOME soigné, bâti sur les technologies libres les plus récentes.' WHERE name = 'Fedora Workstation';
UPDATE distribution SET description = 'Édition destinée aux enseignants et aux élèves, livrée avec des outils pédagogiques intégrés.' WHERE name = 'Zorin OS Education';
