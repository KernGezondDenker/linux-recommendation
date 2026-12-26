import { useEffect, useState } from 'react'

// ce qu'on dit de chaque logiciel, selon sa disponibilite sous Linux. les
// cles sont les valeurs de linuxAvailability rendues par le catalogue
const MESSAGES = {
  NONE: "Ce logiciel n'existe pas sous Linux.",
  ALL_DISTROS: 'Ce logiciel existe sous Linux\u00A0: vous pouvez le garder.',
  DISTRO_SPECIFIC: "Disponible sous Linux, mais l'installation dépend de la distribution.",
}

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

  const [alternatives, setAlternatives] = useState(null)   // null : rien a montrer
  const [erreurAlternatives, setErreurAlternatives] = useState(false)

  // a chaque changement de logiciel, on demande ses alternatives
  useEffect(() => {
    // on efface d'abord l'ancien resultat : les alternatives de Word ne
    // doivent pas rester affichees sous Photoshop
    setAlternatives(null)
    setErreurAlternatives(false)
    if (choisi === '') return

    // l'utilisateur peut changer d'avis avant la reponse : une reponse
    // arrivee en retard est ignoree
    let annule = false
    fetch(`${api}/api/v1/applications/${choisi}/alternatives`)
      .then(r => {
        if (!r.ok) throw new Error(`Le catalogue a repondu ${r.status}.`)
        return r.json()
      })
      .then(liste => { if (!annule) setAlternatives(liste) })
      .catch(err => {
        console.error('chargement des alternatives', err)
        if (!annule) setErreurAlternatives(true)
      })

    return () => { annule = true }
  }, [api, choisi])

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

  // le logiciel choisi, en entier. un select rend du TEXTE ('3') et l'id du
  // catalogue est un NOMBRE (3) : sans conversion, === ne trouve jamais rien
  const logiciel = logiciels?.find(l => l.id === Number(choisi))

  return (
    <section className="alternatives">
      <h2>Vos logiciels sous Linux</h2>
      {/* hors du bloc depliable : on doit savoir a quoi sert la rubrique avant de
          l'ouvrir. un seul exemple, la liste complete vient du catalogue */}
      <p className="sous-titre">
        Certains logiciels Windows, comme Microsoft Word, n'existent pas sous Linux.
        Avant de changer, vérifiez si vous pourrez garder les vôtres, ou par quoi
        les remplacer.
      </p>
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

      {/* aria-live : un lecteur d'ecran lit le resultat des qu'il change,
          sans que l'utilisateur ait a le chercher */}
      {ouvert && logiciels && (
        <div aria-live="polite">
          {/* la reponse a la premiere question du visiteur : puis-je le garder ?
              seule la mauvaise nouvelle est encadree : si tout l'etait, plus
              rien ne se remarquerait */}
          {logiciel && (
            <p className={logiciel.linuxAvailability === 'NONE' ? 'avertissement' : undefined}>
              {MESSAGES[logiciel.linuxAvailability]}
            </p>
          )}
          {erreurAlternatives && (
            <p className="erreur">
              Les alternatives n'ont pas pu être chargées. Choisissez un autre
              logiciel, puis revenez à celui-ci.
            </p>
          )}
          {/* seulement si le logiciel n'existe pas sous Linux : quand on peut le
              garder, l'absence d'alternative n'est pas un manque. ?. : juste apres le
              retour a « Choisissez un logiciel », il n'y a plus de logiciel choisi */}
          {alternatives && alternatives.length === 0 && logiciel?.linuxAvailability === 'NONE' && (
            <p>Aucun autre logiciel n'est proposé pour celui-ci.</p>
          )}
          {alternatives && alternatives.length > 0 && (
            <>
              <h3>Alternatives sous Linux</h3>
              <ul>
                {alternatives.map(a => <li key={a.id}>{a.name}</li>)}
              </ul>
            </>
          )}
        </div>
      )}

    </section>
  )
}