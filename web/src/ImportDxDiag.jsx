import { useState } from 'react'
import { reduireRapport, versFormulaire } from './dxdiag.js'

const NON_RECONNU =
  "Ce texte ne ressemble pas à un rapport DxDiag. Copiez tout le contenu du fichier enregistré par DxDiag, " +
  'ou remplissez les champs vous-même.'

// le message d'une panne (#251) : distinct de NON_RECONNU, car le rapport n'y est
// pour rien. remplir les champs a la main reste toujours possible
const PANNE =
  "Le rapport n'a pas pu être lu. Vérifiez votre connexion internet et réessayez dans une minute, " +
  'ou remplissez les champs vous-même.'

/**
 * La zone ou coller son rapport DxDiag (us #78, tache #82).
 *
 * Elle ne connait pas le formulaire : elle rend les valeurs lues a son
 * parent par onValeurs, et c'est App qui les range dans son etat.
 *
 * @param {{ api: string, onValeurs: (valeurs: Record<string, string | boolean>) => void }} props
 */
export default function ImportDxDiag({ api, onValeurs }) {
  // le bloc DxDiag est ferme a l'ouverture de la page (#239)
  const [ouvert, setOuvert] = useState(false)
  const [texte, setTexte] = useState('')
  const [chargement, setChargement] = useState(false)
  const [erreur, setErreur] = useState(null)
  // apres une lecture reussie : { manquants, coeursLogiques }
  const [bilan, setBilan] = useState(null)

  // rien a lire, ou une lecture deja en cours
  const inactif = chargement || texte.trim() === ''

  async function lire() {
    // aria-disabled n'empeche pas le clic, contrairement a disabled
    if (inactif) return

    setErreur(null)
    setBilan(null)

    // rien d'utile dans le texte : inutile de deranger le serveur
    const rapport = reduireRapport(texte)
    if (!rapport) {
      setErreur(NON_RECONNU)
      return
    }

    setChargement(true)
    try {
      const r = await fetch(`${api}/api/v1/hardware/parse-dxdiag`, {
        method: 'POST',
        headers: { 'Content-Type': 'text/plain' },
        body: rapport,
      })

      // 422 : des etiquettes connues, mais aucune valeur lisible. return et non
      // throw : le catch est reserve aux pannes (voir envoyer dans App)
      if (r.status === 422) {
        setErreur(NON_RECONNU)
        return
      }
      // ce texte ne va que dans la console, jamais a l'ecran
      if (!r.ok) throw new Error(`Le service a repondu ${r.status}.`)

      const materiel = await r.json()
      const { valeurs, manquants } = versFormulaire(materiel)
      onValeurs(valeurs)
      setBilan({ manquants, coeursLogiques: materiel.cpuCoresAreLogical })
      // le rapport a servi, on ne le garde nulle part, pas meme a l'ecran (RG-04)
      setTexte('')
    } catch (err) {
      // on arrive aussi ici si le reseau tombe. jamais err.message a l'ecran : ce
      // serait un code http ou le texte anglais du navigateur
      console.error('lecture du rapport DxDiag', err)
      setErreur(PANNE)
    } finally {
      setChargement(false)
    }
  }

  return (
    <div className="import-dxdiag">
      {/* replie par defaut : le tutoriel est facultatif et prenait presque un
          ecran (#239). un vrai bouton, qui dit ce qu'on y gagne, pour qu'un
          debutant pense a l'ouvrir. son texte ne change pas : aria-expanded
          annonce deja si le bloc est ouvert */}
      <button type="button" className="deplier" aria-expanded={ouvert}
        aria-controls="panneau-dxdiag" onClick={() => setOuvert(!ouvert)}>
        Remplir automatiquement avec DxDiag
      </button>
      <p className="aide">Facultatif. Sinon, remplissez les champs ci-dessous.</p>

      {/* hidden masque le bloc sans le detruire, et le retire aussi du clavier
          et des lecteurs d'ecran */}
      <div id="panneau-dxdiag" hidden={!ouvert}>
        {/* le tutoriel (us #83, tache #84) est AVANT la zone : on le suit dans
            l'ordre, et la derniere etape mene a la zone.
            libelles « entre guillemets » : ceux de Windows en francais */}
        <div className="tutoriel">
          <p id="titre-tutoriel">
            Pour ne pas remplir les champs à la main, vous pouvez coller un rapport DxDiag&nbsp;:
            un fichier créé par Windows, qui décrit votre ordinateur. Voici comment l'obtenir&nbsp;:
          </p>
          <ol aria-labelledby="titre-tutoriel">
            <li>
              Appuyez en même temps sur la touche <kbd>Windows</kbd> (celle avec le logo Windows)
              et sur la touche <kbd>R</kbd>. La petite fenêtre «&nbsp;Exécuter&nbsp;» s'ouvre.
            </li>
            <li>
              Tapez <kbd>dxdiag</kbd>, puis appuyez sur <kbd>Entrée</kbd>. Si Windows propose de
              vérifier la signature des pilotes, répondez «&nbsp;Oui&nbsp;».
            </li>
            <li>
              Attendez que la barre de progression disparaisse, puis cliquez sur
              «&nbsp;Enregistrer toutes les informations&nbsp;».
            </li>
            <li>
              Choisissez le Bureau, gardez le nom proposé (DxDiag), puis cliquez sur
              «&nbsp;Enregistrer&nbsp;».
            </li>
            <li>
              Sur le Bureau, ouvrez le fichier DxDiag d'un double-clic. Appuyez
              sur <kbd>Ctrl</kbd>+<kbd>A</kbd> pour tout sélectionner, puis
              sur <kbd>Ctrl</kbd>+<kbd>C</kbd> pour copier.
            </li>
            <li>
              Revenez sur cette page, cliquez dans la zone ci-dessous, appuyez
              sur <kbd>Ctrl</kbd>+<kbd>V</kbd> pour coller, puis cliquez sur
              «&nbsp;Remplir les champs&nbsp;».
            </li>
          </ol>
        </div>

        <label>
          <span>Rapport DxDiag (facultatif)</span>
          <textarea rows={5} value={texte} aria-describedby="aide-dxdiag"
            onChange={e => setTexte(e.target.value)} />
        </label>
        <p id="aide-dxdiag" className="aide">
          Les étapes ci-dessus expliquent comment obtenir ce rapport.
          Seules les lignes sur votre matériel sont envoyées, et le rapport n'est pas conservé.
        </p>
        {/* type="button" : sans lui, un bouton place dans un form l'envoie.
            aria-disabled et non disabled : le navigateur retire le focus a un
            bouton desactive, et au clavier on ne sait plus ou l'on est (#152) */}
        <button type="button" onClick={lire} aria-disabled={inactif}>
          {chargement ? 'Lecture en cours…' : 'Remplir les champs'}
        </button>

        {erreur && <p className="erreur" role="alert">{erreur}</p>}

        {/* la zone status existe des le depart, vide : un lecteur d'ecran
            annonce un changement de contenu, pas toujours une zone qui apparait */}
        <div role="status">
          {bilan && (
            <div className="bilan">
              <p>Les champs ci-dessous ont été remplis. Vérifiez-les et corrigez-les si besoin.</p>
              {bilan.coeursLogiques && (
                <p>
                  Nombre de cœurs&nbsp;: DxDiag compte les processeurs logiques, souvent deux
                  fois plus nombreux que les cœurs. Contrôlez ce champ avec son aide.
                </p>
              )}
              {bilan.manquants.length > 0 && (
                <p>Absents du rapport, à compléter vous-même&nbsp;: {bilan.manquants.join(', ')}.</p>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
