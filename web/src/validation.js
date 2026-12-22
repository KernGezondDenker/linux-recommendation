// la validation des champs numeriques du formulaire : leurs bornes (CHAMPS)
// et les messages d'erreur affiches avant l'envoi.
//
// fichier separe de App.jsx, et sans react : des fonctions pures, qu'on peut
// tester sans navigateur (tache 77). la validation du serveur reste la
// garantie (cahier §7.2) ; celle-ci est un confort pour l'utilisateur

// les quatre champs numeriques, decrits une fois au lieu d'etre recopies
// quatre fois. 'min' et 'max' reprennent EXACTEMENT les @Min/@Max du
// record Request cote java : si les deux listes divergent, le navigateur
// laisse passer une valeur que le serveur refusera par un 400
//
// 'nom' est la cle envoyee au serveur : ne pas y toucher. 'libelle' n'est que
// du texte affiche. « Stockage » et non « Stockage disponible » : on demande
// la taille du disque, pas l'espace encore libre (#197)
export const CHAMPS = [
  { nom: 'ramMb',     libelle: 'Mémoire vive (Mo)',  min: 128, max: 1048576 },
  { nom: 'storageGb', libelle: 'Stockage (Go)',  min: 1,   max: 1048576 },
  { nom: 'cpuMhz',    libelle: 'Fréquence du processeur (MHz)', min: 1,   max: 100000 },
  { nom: 'cpuCores',  libelle: 'Nombre de cœurs',             min: 1,   max: 256 },
]

// affiche une borne a la francaise : 1048576 -> « 1 048 576 »
const fmt = n => n.toLocaleString('fr-FR')

/**
 * Renvoie le message d'erreur d'un champ numerique, ou null s'il est valide.
 *
 * @param {{nom: string, libelle: string, min: number, max: number}} champ une entree de CHAMPS
 * @param {string} brut le texte saisi, tel que range dans form
 * @returns {string | null}
 */
export function messageErreur(champ, brut) {
  // en premier : Number('') vaut 0, le message parlerait sinon de bornes
  if (brut === '') return 'Ce champ est obligatoire.'

  const valeur = Number(brut)

  // un seul test pour 2.5 et NaN
  if (!Number.isInteger(valeur)) return 'Saisissez un nombre entier, sans virgule.'

  // bornes INCLUSES, comme @Min/@Max cote serveur
  if (valeur < champ.min || valeur > champ.max)
    return `Saisissez une valeur entre ${fmt(champ.min)} et ${fmt(champ.max)}.`

  return null
}

/**
 * Renvoie les erreurs de tout le formulaire, sous la forme { nomDuChamp: message }.
 * Un champ valide n'y figure pas : un objet vide veut dire « formulaire valide ».
 *
 * @param {Record<string, unknown>} form l'etat du formulaire
 * @returns {Record<string, string>}
 */
export function erreursDuFormulaire(form) {
  return Object.fromEntries(
    CHAMPS.map(c => [c.nom, messageErreur(c, form[c.nom])])
      .filter(([_, msg]) => msg !== null)
  )
}
