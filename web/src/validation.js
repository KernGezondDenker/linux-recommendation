// la validation des champs numeriques du formulaire : leurs bornes et leur
// texte d'aide (CHAMPS), et les messages d'erreur affiches avant l'envoi.
//
// fichier separe de App.jsx, et sans react : des fonctions pures, qu'on peut
// tester sans navigateur (tache 77). la validation du serveur reste la
// garantie (cahier §7.2) ; celle-ci est un confort pour l'utilisateur

// les quatre champs numeriques, decrits une fois au lieu d'etre recopies
// quatre fois. 'min' et 'max' reprennent les @Min/@Max du record Request
// cote java : plus larges, le navigateur laisserait passer une valeur que le
// serveur refuserait par un 400.
// seule exception, le minimum de cpuMhz, plus strict ici : le serveur accepte
// 1 MHz, mais 0,21 GHz est surtout une faute de frappe pour 2,1. 500 et non
// 1000 : des portables recents ont une vitesse de base sous 1 GHz (#247)
//
// 'nom' est la cle envoyee au serveur : ne pas y toucher. 'libelle' n'est que
// du texte affiche. « Stockage » et non « Stockage disponible » : on demande
// la taille du disque, pas l'espace encore libre (#197)
//
// 'aide' dit ou lire la valeur sous Windows 11 (#197). chaque texte se suffit
// a lui-meme : un lecteur d'ecran le lit seul, sans celui du champ precedent.
// \u00A0 = espace insecable, pour ne pas couper la ligne avant « : »
//
// 'exemple' : le texte gris affiche tant que le champ est vide (#237). il
// disparait des la premiere frappe : le libelle et l'aide doivent donc suffire
//
// 'facteur' : par combien multiplier la saisie pour obtenir l'unite de l'API
// (#236). 1 = meme unite des deux cotes. l'API garde les Mo et les MHz
export const CHAMPS = [
  {
    nom: 'ramMb', libelle: 'Mémoire vive (Go)', min: 128, max: 1048576, facteur: 1024, exemple: '16',
    // windows retire du total la memoire reservee au materiel : un pc de 8 Go
    // affiche 7,8 et perdrait les distributions qui en demandent 8 (#247)
    aide: 'Ouvrez le Gestionnaire des tâches (Ctrl+Maj+Échap), puis Performances > Mémoire. ' +
          'Le total est affiché en haut à droite, en Go. ' +
          'Arrondissez au nombre entier supérieur. ' +
          'Exemple\u00A0: 15,8 Go = 16.',
  },
  {
    nom: 'storageGb', libelle: 'Stockage (Go)', min: 1, max: 1048576, facteur: 1, exemple: '475',
    // 1000 et non une conversion exacte : la plus grande exigence du catalogue
    // est de 50 Go (Bazzite), donc la precision ne change rien au resultat (#227)
    aide: "Ouvrez l'Explorateur de fichiers, puis Ce PC. Sous le disque C:, prenez le second nombre. " +
          'Exemple\u00A0: «\u00A066,6 Go libres sur 475 Go\u00A0» = 475. ' +
          "S'il est en To, écrivez 1000.",
  },
  {
    nom: 'cpuMhz', libelle: 'Fréquence du processeur (GHz)', min: 500, max: 100000, facteur: 1000, exemple: '2,10',
    aide: 'Ouvrez le Gestionnaire des tâches (Ctrl+Maj+Échap), puis Performances > Processeur. ' +
          'Sous le graphique, lisez la ligne «\u00A0Vitesse de base\u00A0», en GHz. ' +
          'Exemple\u00A0: 2,10 GHz = 2,10.',
  },
  {
    nom: 'cpuCores', libelle: 'Nombre de cœurs', min: 1, max: 256, facteur: 1, exemple: '6',
    aide: 'Ouvrez le Gestionnaire des tâches (Ctrl+Maj+Échap), puis Performances > Processeur. ' +
          'Sous le graphique, lisez la ligne «\u00A0Cœurs\u00A0», et non «\u00A0Processeurs logiques\u00A0». ' +
          'Exemple\u00A0: Cœurs\u00A0: 6 = 6.',
  },
]

// les aides des deux cases a cocher (#197). PAS dans CHAMPS : envoyer() y passe
// chaque valeur dans versApi(), qui attend du texte : une case cochee la ferait planter.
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

// la virgule et le point sont acceptes : Windows en francais affiche « 15,8 ».
// un texte illisible donne NaN
const lireNombre = brut => Number(brut.replace(',', '.'))

/**
 * Convertit le texte saisi vers l'unite attendue par l'API (#236).
 *
 * Un texte illisible donne NaN, que messageErreur sait deja refuser.
 *
 * @param {{facteur: number}} champ une entree de CHAMPS
 * @param {string} brut le texte saisi
 * @returns {number}
 */
export function versApi(champ, brut) {
  const nombre = lireNombre(brut)

  // pas d'arrondi sans conversion : 2.5 coeurs deviendrait 3 sans prevenir,
  // au lieu d'etre refuse
  if (champ.facteur === 1) return nombre

  // l'API attend un entier, et 2.03 * 1000 donne 2029.9999999999998
  return Math.round(nombre * champ.facteur)
}

/**
 * L'inverse de versApi : convertit une valeur de l'API en texte pour le
 * formulaire (#236). Sert aux valeurs lues dans un rapport DxDiag.
 *
 * @param {{facteur: number}} champ une entree de CHAMPS
 * @param {number} valeur un nombre dans l'unite de l'API
 * @returns {string}
 */
export function versSaisie(champ, valeur) {
  const convertie = valeur / champ.facteur

  // deux decimales au plus : 16179 Mo donnerait sinon « 15,7998046875 »
  const arrondie = Math.round(convertie * 100) / 100

  // la virgule, comme Windows en francais
  return String(arrondie).replace('.', ',')
}

// affiche une borne a la francaise : 1048576 -> « 1 048 576 »
const fmt = n => n.toLocaleString('fr-FR')

/**
 * Renvoie le message d'erreur d'un champ numerique, ou null s'il est valide.
 *
 * @param {{nom: string, libelle: string, min: number, max: number, facteur: number, exemple: string, aide: string}} champ une entree de CHAMPS
 * @param {string} brut le texte saisi, tel que range dans form
 * @returns {string | null}
 */
export function messageErreur(champ, brut) {
  // en premier : Number('') vaut 0, le message parlerait sinon de bornes.
  // trim : des espaces seuls valent 0 aussi
  if (brut.trim() === '') return 'Ce champ est obligatoire.'

  // la saisie telle quelle, et non versApi : son arrondi ferait passer
  // 0,1249 Go pour 128 Mo, donc pour une valeur valide (#247)
  const valeur = lireNombre(brut)

  // « 16 Go » ou « 1 024 » : le message sur les entiers serait trompeur
  if (Number.isNaN(valeur)) return 'Saisissez seulement un nombre, sans espace ni unité.'

  // ne concerne que les champs sans conversion : les autres acceptent les decimales
  if (champ.facteur === 1 && !Number.isInteger(valeur)) return 'Saisissez un nombre entier, sans virgule.'

  // les bornes de CHAMPS sont dans l'unite de l'API : on les ramene a celle de
  // la saisie. bornes INCLUSES, comme @Min/@Max cote serveur
  const min = champ.min / champ.facteur
  const max = champ.max / champ.facteur
  if (valeur < min || valeur > max)
    return `Saisissez une valeur entre ${fmt(min)} et ${fmt(max)}.`

  return null
}

/**
 * Renvoie les erreurs de tout le formulaire, sous la forme { nomDuChamp: message }.
 * Un champ valide n'y figure pas : un objet vide veut dire « formulaire valide ».
 *
 * Les erreurs sont ajoutees dans l'ordre de l'ecran : la premiere cle est donc
 * le premier champ a completer, celui qui recevra le focus (#237).
 *
 * @param {Record<string, unknown>} form l'etat du formulaire
 * @returns {Record<string, string>}
 */
export function erreursDuFormulaire(form) {
  const erreurs = {}

  // '' = aucun niveau choisi. un niveau choisi est un nombre de 1 a 5 (#237)
  if (form.skillLevel === '') erreurs.skillLevel = 'Choisissez votre niveau.'

  // le serveur accepte une liste vide, mais le critere d'usage vaudrait alors 0
  // pour toutes les distributions (cahier §2.3) : le conseil ignorerait le besoin
  if (form.selectedUseCases.length === 0)
    erreurs.selectedUseCases = 'Cochez au moins un usage.'

  for (const champ of CHAMPS) {
    const message = messageErreur(champ, form[champ.nom])
    if (message !== null) erreurs[champ.nom] = message
  }

  return erreurs
}
