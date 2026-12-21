-- =====================================================================
-- V6__ajouter_is_lightweight.sql
--
-- Vocation de légèreté (US #170, tâche #173). is_lightweight est un
-- FAIT relevé, et non une note : la distribution est légère si le
-- projet annonce lui-même viser le matériel modeste ou ancien (grille
-- de codage §5.6). Des exigences matérielles basses ne suffisent pas :
-- la phase 1 du moteur et le critère de confort les comptent déjà.
--
-- NOT NULL DEFAULT FALSE, comme ships_proprietary_drivers (V1) : le
-- défaut remplit les cinq distributions existantes, toutes non légères
-- (registre des attributions §2). Xubuntu, légère, arrive avec V7.
--
-- Schéma seul : MySQL ne sait pas annuler un ALTER TABLE. Séparer le
-- schéma (V6) des données (V7) évite qu'un INSERT en échec laisse une
-- migration à moitié appliquée.
--
-- V1 à V5 ne sont pas modifiées : une migration appliquée ne change jamais.
-- =====================================================================

ALTER TABLE distribution
    ADD COLUMN is_lightweight BOOLEAN NOT NULL DEFAULT FALSE AFTER supports_32bit;
