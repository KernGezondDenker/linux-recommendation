// l'import du rapport DxDiag (us #78), cote navigateur : reduire le texte
// colle avant l'envoi, puis traduire la reponse pour le formulaire.
//
// fichier separe et sans react, comme validation.js : des fonctions pures,
// testables sans navigateur. la lecture des valeurs, elle, reste dans
// DxDiagParser cote java : ce fichier ne fait que choisir des lignes
import { CHAMPS, versSaisie } from './validation.js'

// les seules etiquettes que lit DxDiagParser. si une etiquette est ajoutee
// la-bas, l'ajouter ici aussi, sinon elle n'arrivera jamais au serveur
const ETIQUETTES = ['Operating System', 'Processor', 'Memory', 'Card name', 'Drive', 'Total Space']

/**
 * Ne garde du rapport que les lignes utiles au parseur.
 *
 * Deux raisons :
 * - un rapport complet depasse souvent 100 Ko sous Windows 10 et 11, et le
 *   serveur refuse plus de 64 Ko (cahier §7.2) ;
 * - le nom du PC et le reste du rapport ne quittent pas le navigateur
 *   (RG-04, RG-05). le site est servi en http : ils circuleraient en clair.
 *
 * Les espaces insecables, qu'un copier-coller peut ajouter, deviennent des
 * espaces simples : sinon « Operating System » n'est pas reconnu ici, et le
 * serveur ne lit pas la valeur de « Memory: 8192MB RAM » (#247).
 *
 * @param {string} texte le rapport colle
 * @returns {string} les lignes utiles, ou '' si aucune n'est reconnue
 */
export function reduireRapport(texte) {
  return texte
    // \u00A0 = espace insecable, \u202F = espace fine insecable
    .replace(/[\u00A0\u202F]/g, ' ')
    .split(/\r?\n/)
    .filter(ligne => {
      const deuxPoints = ligne.indexOf(':')
      return deuxPoints > 0 && ETIQUETTES.includes(ligne.slice(0, deuxPoints).trim())
    })
    .join('\n')
}

// les champs materiels et leur nom a l'ecran, dans l'ordre du formulaire
const NOMS = {
  ...Object.fromEntries(CHAMPS.map(c => [c.nom, c.libelle])),
  hasProprietaryGpu: 'Carte graphique NVIDIA',
  is32bitOnly: 'Processeur 32 bits uniquement',
}

/**
 * Traduit la reponse du serveur pour le formulaire.
 *
 * Une valeur null (« le rapport ne le dit pas ») ne va pas dans `valeurs` :
 * le champ garde ce qu'il contenait, et son nom va dans `manquants`.
 *
 * @param {Record<string, number | boolean | null>} materiel la reponse de parse-dxdiag
 * @returns {{ valeurs: Record<string, string | boolean>, manquants: string[] }}
 */
export function versFormulaire(materiel) {
  const valeurs = {}
  const manquants = []

  for (const [nom, libelle] of Object.entries(NOMS)) {
    const valeur = materiel[nom] ?? null
    // undefined pour les deux cases a cocher : elles ne sont pas dans CHAMPS
    const champ = CHAMPS.find(c => c.nom === nom)

    if (valeur === null) manquants.push(libelle)
    // le serveur repond en Mo et en MHz, le champ est en Go et en GHz (#236).
    // versSaisie rend du TEXTE, comme une saisie (voir App.jsx)
    else valeurs[nom] = champ ? versSaisie(champ, valeur) : valeur
  }
  return { valeurs, manquants }
}
