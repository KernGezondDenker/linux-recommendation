import { useState } from 'react'

// une seule constante pour le texte affiche et pour le nom lu par un lecteur
// d'ecran : les deux ne peuvent pas diverger. \u00A0 = espace insecable
const QUESTION = 'Où trouver cette valeur\u00A0?'

/**
 * L'aide d'un champ, fermee au depart et ouverte par un bouton (#238).
 *
 * Toujours visibles, les six aides chargeaient le formulaire (essai #227). un
 * vrai bouton et non une info-bulle au survol, qui n'existe ni au clavier ni sur
 * un ecran tactile (NF-04, #197).
 *
 * @param {{ id: string, sujet: string, texte: string }} props
 *   id : celui que le champ cite dans aria-describedby.
 *   sujet : le libelle du champ, pour distinguer les six boutons a l'ecoute
 */
export default function Aide({ id, sujet, texte }) {
  const [ouverte, setOuverte] = useState(false)

  return (
    <>
      {/* type="button" : sans lui, un bouton place dans un form l'envoie.
          onMouseDown : sans lui, l'appui fait quitter le champ en cours, le message
          « obligatoire » s'affiche, le bouton descend et le clic tombe a cote */}
      <button type="button" className="deplier ouvrir-aide"
        aria-label={`${QUESTION} ${sujet}`}
        aria-expanded={ouverte} aria-controls={id}
        onMouseDown={e => e.preventDefault()}
        onClick={() => setOuverte(!ouverte)}>
        {QUESTION}
      </button>
      {/* hidden et non {ouverte && ...} : le texte reste dans la page, donc le
          champ garde sa description meme quand l'aide est fermee */}
      <p id={id} className="aide" hidden={!ouverte}>{texte}</p>
    </>
  )
}
