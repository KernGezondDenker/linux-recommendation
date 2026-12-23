import { useState } from 'react'

/**
 * Le repertoire des logiciels et de leurs alternatives (US-07, tache #128).
 *
 * Comme VoirFiche, il charge ses donnees au premier clic seulement : la
 * plupart des visiteurs viennent pour la recommandation.
 *
 * @param {{ api: string }} props
 */
export default function AlternativesLogiciels({ api }) {
  const [ouvert, setOuvert] = useState(false)
  const [logiciels, setLogiciels] = useState(null)   // null : pas encore charges
  const [erreur, setErreur] = useState(false)
  // l'id du logiciel choisi. un select rend toujours du TEXTE : '' veut
  // dire « rien de choisi »
  const [choisi, setChoisi] = useState('')

  async function basculer() {
    setOuvert(!ouvert)
    // on vient de fermer, ou la liste est deja la : rien a charger
    if (ouvert || logiciels) return

    setErreur(false)
    try {
      const r = await fetch(`${api}/api/v1/applications`)
      if (!r.ok) throw new Error(`Le catalogue a repondu ${r.status}.`)
      setLogiciels(await r.json())
    } catch (err) {
      // la cause exacte reste dans la console, le message affiche dit
      // seulement quoi faire
      console.error('chargement des logiciels', err)
      setErreur(true)
    }
  }

  return (
    <section>
      <h2>Vos logiciels sous Linux</h2>
      {/* aria-expanded : un lecteur d'ecran annonce si le bloc est ouvert */}
      <button type="button" className="voir-fiche" aria-expanded={ouvert} onClick={basculer}>
        {ouvert ? 'Masquer' : 'Voir'} les alternatives à mes logiciels
      </button>

      {ouvert && erreur && (
        <p className="erreur" role="alert">
          La liste n'a pas pu être chargée. Fermez ce bloc puis rouvrez-le pour réessayer.
        </p>
      )}
      {ouvert && !erreur && !logiciels && <p role="status" className="aide">Chargement des logiciels…</p>}

      {ouvert && logiciels && (
        <label>
          <span>Votre logiciel</span>
          <select value={choisi} onChange={e => setChoisi(e.target.value)}>
            <option value="">Choisissez un logiciel</option>
            {logiciels.map(l => <option key={l.id} value={l.id}>{l.name}</option>)}
          </select>
        </label>
      )}
    </section>
  )
}