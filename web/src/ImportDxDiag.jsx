import { useState } from 'react'
import { reduireRapport, versFormulaire } from './dxdiag.js'

const NON_RECONNU =
  "Ce texte ne ressemble pas à un rapport DxDiag. Copiez tout le contenu du fichier enregistré par DxDiag, " +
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
  const [texte, setTexte] = useState('')
  const [chargement, setChargement] = useState(false)
  const [erreur, setErreur] = useState(null)
  // apres une lecture reussie : { manquants, coeursLogiques }
  const [bilan, setBilan] = useState(null)

  async function lire() {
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
      // 422 : des etiquettes connues, mais aucune valeur lisible
      if (r.status === 422) throw new Error(NON_RECONNU)
      if (!r.ok) throw new Error(`Le service a repondu ${r.status}.`)

      const materiel = await r.json()
      const { valeurs, manquants } = versFormulaire(materiel)
      onValeurs(valeurs)
      setBilan({ manquants, coeursLogiques: materiel.cpuCoresAreLogical })
      // le rapport a servi, on ne le garde nulle part, pas meme a l'ecran (RG-04)
      setTexte('')
    } catch (err) {
      // on arrive aussi ici si le reseau tombe
      setErreur(err.message)
    } finally {
      setChargement(false)
    }
  }

  return (
    <div className="import-dxdiag">
      <label>
        <span>Rapport DxDiag (facultatif)</span>
        <textarea rows={5} value={texte} aria-describedby="aide-dxdiag"
          onChange={e => setTexte(e.target.value)} />
      </label>
      <p id="aide-dxdiag" className="aide">
        Pour éviter de remplir les champs à la main&nbsp;: appuyez sur Windows+R, tapez
        «&nbsp;dxdiag&nbsp;», puis cliquez sur «&nbsp;Enregistrer toutes les informations&nbsp;».
        Ouvrez le fichier obtenu, copiez tout son contenu et collez-le ici.
        Seules les lignes sur votre matériel sont envoyées, et le rapport n'est pas conservé.
      </p>
      {/* type="button" : sans lui, un bouton place dans un form l'envoie */}
      <button type="button" onClick={lire} disabled={chargement || texte.trim() === ''}>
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
              <p>Absents du rapport, à vérifier vous-même&nbsp;: {bilan.manquants.join(', ')}.</p>
            )}
          </div>
        )}
      </div>
    </div>
  )
}
