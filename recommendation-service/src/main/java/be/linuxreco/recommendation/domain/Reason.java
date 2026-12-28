package be.linuxreco.recommendation.domain;

// un motif = UNE raison pour laquelle le moteur a ajoute ou retire des
// points a une distribution (RG-03).
//
// pourquoi un enum et plus une String :
//   - le domaine dit CE QUI s'est passe (le "quoi"), pas COMMENT le dire
//     a un utilisateur (le "comment"). la phrase en francais est une
//     affaire de presentation : elle vit dans l'infrastructure (rest),
//     comme le reste de ce qui touche a l'exterieur (architecture
//     hexagonale, cahier §5.3)
//   - les tests comparent des constantes, plus des morceaux de phrase :
//     reformuler un motif ne casse plus aucun test du moteur
//   - l'internationalisation (cahier §11) se fera sans toucher au moteur
//
// regle de la v2.9 (§2.3) a garder en tete : un critere nul sur une
// echelle ascendante (usage, confort, legerete) ne produit AUCUN motif ;
// l'ecart de competence nul en produit un (SKILL_MATCH).
public enum Reason {
    USAGE_MATCH, // usage > 0
    SKILL_MATCH, // difficulte == niveau declare
    SKILL_HARDER, // difficulte > niveau declare
    SKILL_EASIER, // difficulte < niveau declare
    HARDWARE_COMFORT, // comfort > 0
    DRIVERS_INCLUDED, // driver > 0
    DRIVERS_MANUAL, // driver < 0
    LIGHTWEIGHT_WISH // lightweight > 0 : case cochee ET distribution legere
}
