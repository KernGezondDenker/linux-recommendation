import { useState } from 'react'
import FicheDistribution from './FicheDistribution.jsx'

/**
 * Le bouton qui ouvre la fiche d'une distribution (F5, tache #123).
 *
 * Il charge le catalogue au premier clic seulement : la plupart des
 * visiteurs n'ouvriront pas toutes les fiches. l'api rend toute la liste
 * (quatorze distributions), on y cherche la notre par son id.
 *
 * @param {{ api: string, id: number, nom: string }} props
 */
export default function VoirFiche({ api, id, nom }) {
  const [ouverte, setOuverte] = useState(false)
  const [distribution, setDistribution] = useState(null)   // null : pas encore chargee
  const [erreur, setErreur] = useState(false)

  async function basculer() {
    setOuverte(!ouverte)
    // on vient de fermer, ou la fiche est deja la : rien a charger
    if (ouverte || distribution) return

    setErreur(false)
    try {
      const r = await fetch(`${api}/api/v1/distributions`)
      if (!r.ok) throw new Error(`Le catalogue a repondu ${r.status}.`)
      const liste = await r.json()
      const trouvee = liste.find(d => d.id === id)
      if (!trouvee) throw new Error(`La distribution ${id} est absente du catalogue.`)
      setDistribution(trouvee)
    } catch (err) {
      // la cause exacte reste dans la console : le message affiche, lui,
      // dit seulement quoi faire
      console.error('chargement de la fiche', err)
      setErreur(true)
    }
  }

  return (
    <>
      {/* aria-expanded : un lecteur d'ecran annonce si la fiche est ouverte.
          le nom est dans le texte, sinon trois boutons seraient identiques */}
      <button type="button" className="voir-fiche" aria-expanded={ouverte} onClick={basculer}>
        {ouverte ? 'Masquer' : 'Voir'} la fiche de {nom}
      </button>
      {ouverte && erreur && (
        <p className="erreur" role="alert">
          La fiche n'a pas pu être chargée. Fermez-la puis rouvrez-la pour réessayer.
        </p>
      )}
      {ouverte && !erreur && !distribution && <p role="status" className="aide">Chargement de la fiche…</p>}
      {ouverte && distribution && <FicheDistribution distribution={distribution} />}
    </>
  )
}