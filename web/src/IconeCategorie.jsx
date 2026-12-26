import { TRACES } from './IconeUsage.jsx'

// le dessin de chaque categorie de logiciel. quatre reprennent celui d'un usage, trois
// sont nouveaux, sur la meme grille de 24 x 24. les cles sont les libelles de
// application.category en base, accents compris : une categorie n'a pas de code
const TRACES_CATEGORIES = {
  'Bureautique': TRACES.OFFICE,
  'Jeux': TRACES.GAMING,
  'Graphisme': TRACES.CREATIVE,
  'Développement': TRACES.DEVELOPMENT,
  // une camera
  'Vidéo': 'M3 6h12v12H3zM15 10l6-3v10l-6-3z',
  // deux notes de musique
  'Audio': 'M9 18V5l11-2v13M9 18a3 3 0 1 1-6 0a3 3 0 0 1 6 0zM20 16a3 3 0 1 1-6 0a3 3 0 0 1 6 0z',
  // une equerre
  'Conception': 'M4 20V5l15 15zM8 16v-2.5l2.5 2.5z',
}

/**
 * L'icone de la categorie d'un logiciel, purement decorative (#245).
 *
 * Une categorie sans dessin n'affiche rien : le nom du logiciel suffit. C'est le
 * cas de celles qui n'ont pas de logiciel de remplacement, comme « Navigation ».
 *
 * @param {{ categorie: string }} props la categorie, telle que rendue par l'api
 */
export default function IconeCategorie({ categorie }) {
  const trace = TRACES_CATEGORIES[categorie]
  if (!trace) return null

  // aria-hidden : le nom du logiciel est ecrit a cote
  return (
    <svg className="icone" viewBox="0 0 24 24" aria-hidden="true">
      <path d={trace} />
    </svg>
  )
}
