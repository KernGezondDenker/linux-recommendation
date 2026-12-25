// la validation des champs numeriques du formulaire : leurs bornes et leur
// texte d'aide (CHAMPS), et les messages d'erreur affiches avant l'envoi.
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
//
// 'aide' dit ou lire la valeur sous Windows 11 (#197). chaque texte se suffit
// a lui-meme : un lecteur d'ecran le lit seul, sans celui du champ precedent.
// \u00A0 = espace insecable, pour ne pas couper la ligne avant « : »
//
// 'facteur' : par combien multiplier la saisie pour obtenir l'unite de l'API
// (#236). 1 = meme unite des deux cotes. l'API garde les Mo et les MHz
export const CHAMPS = [
  {
    nom: 'ramMb', libelle: 'Mémoire vive (Mo)', min: 128, max: 1048576,facteur: 1024,
    aide: 'Ouvrez le Gestionnaire des tâches (Ctrl+Maj+Échap), puis Performances > Mémoire. ' +
          'Le total est affiché en haut à droite, en Go\u00A0: multipliez-le par 1024. ' +
          'Exemple\u00A0: 16 Go = 16384 Mo.',
  },
  {
    nom: 'storageGb', libelle: 'Stockage (Go)', min: 1, max: 1048576,facteur: 1,
    // 1000 et non une conversion exacte : la plus grande exigence du catalogue
    // est de 35 Go, donc la precision ne change rien au resultat (#227)
    aide: "Ouvrez l'Explorateur de fichiers, puis Ce PC. Sous le disque C:, prenez le second nombre. " +
          'Exemple\u00A0: «\u00A066,6 Go libres sur 475 Go\u00A0» = 475. ' +
          "S'il est en To, écrivez 1000.",
  },
  {
    nom: 'cpuMhz', libelle: 'Fréquence du processeur (MHz)', min: 1, max: 100000,facteur: 1000,
    aide: 'Ouvrez le Gestionnaire des tâches (Ctrl+Maj+Échap), puis Performances > Processeur. ' +
          'Sous le graphique, lisez la ligne «\u00A0Vitesse de base\u00A0», en GHz\u00A0: multipliez-la par 1000. ' +
          'Exemple\u00A0: 2,10 GHz = 2100 MHz.',
  },
  {
    nom: 'cpuCores', libelle: 'Nombre de cœurs', min: 1, max: 256,facteur: 1,
    aide: 'Ouvrez le Gestionnaire des tâches (Ctrl+Maj+Échap), puis Performances > Processeur. ' +
          'Sous le graphique, lisez la ligne «\u00A0Cœurs\u00A0», et non «\u00A0Processeurs logiques\u00A0». ' +
          'Exemple\u00A0: Cœurs\u00A0: 6 = 6.',
  },
]

// les aides des deux cases a cocher (#197). PAS dans CHAMPS : envoyer() y passe
// chaque valeur dans Number(), et une case cochee partirait comme 1 au lieu de true.
// les cles reprennent les noms des champs du formulaire
export const AIDES_CASES = {
  hasProprietaryGpu:
    'Ouvrez le Gestionnaire des tâches (Ctrl+Maj+Échap), puis Performances. ' +
    'Cliquez sur chaque ligne GPU (GPU 0, GPU 1…)\u00A0: ' +
    "cochez la case si l'un des noms contient «\u00A0NVIDIA\u00A0».",
  is32bitOnly:
    "Sous Windows 11, laissez la case décochée\u00A0: il n'existe qu'en 64 bits. " +
    'Sinon, ouvrez Paramètres > Système > Informations système, ligne «\u00A0Type du système\u00A0»\u00A0: ' +
    'cochez seulement si elle se termine par «\u00A032 bits, processeur x86\u00A0».',
}

/**
 * Convertit le texte saisi vers l'unite attendue par l'API (#236).
 *
 * La virgule et le point sont acceptes : Windows en francais affiche « 15,8 ».
 * Un texte illisible donne NaN, que messageErreur sait deja refuser.
 *
 * @param {{facteur: number}} champ une entree de CHAMPS
 * @param {string} brut le texte saisi
 * @returns {number}
 */
export function versApi(champ, brut) {
  const nombre = Number(brut.replace(',', '.'))

  // pas d'arrondi sans conversion : 2.5 coeurs deviendrait 3 sans prevenir,
  // au lieu d'etre refuse
  if (champ.facteur === 1) return nombre

  // l'API attend un entier, et 2.03 * 1000 donne 2029.9999999999998
  return Math.round(nombre * champ.facteur)
}

// affiche une borne a la francaise : 1048576 -> « 1 048 576 »
const fmt = n => n.toLocaleString('fr-FR')

/**
 * Renvoie le message d'erreur d'un champ numerique, ou null s'il est valide.
 *
 * @param {{nom: string, libelle: string, min: number, max: number, aide: string}} champ une entree de CHAMPS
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
