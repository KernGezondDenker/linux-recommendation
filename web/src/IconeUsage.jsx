// le dessin de chaque usage, sur une grille de 24 x 24 : M deplace le crayon,
// L ou l trace une ligne, a trace un arc. ecrits ici et non pris dans une
// bibliotheque : cinq petits dessins ne justifient pas une dependance de plus.
// les cles sont les codes de use_case.code en base, qui ne changent jamais
export const TRACES = {
  OFFICE: 'M6 3h9l4 4v14H6zM15 3v4h4M9 12h7M9 16h7',
  GAMING: 'M7 8h10a5 5 0 0 1 5 5v1a3 3 0 0 1-5.4 1.8L15 14H9l-1.6 1.8A3 3 0 0 1 2 14v-1a5 5 0 0 1 5-5z' +
          'M7 10v3M5.5 11.5h3M16 11.5h.01M18.5 11.5h.01',
  CREATIVE: 'M3 5h18v14H3zM3 16l5-5 4 4 3-3 6 5M15.5 8.5h.01',
  DEVELOPMENT: 'M8 7l-5 5 5 5M16 7l5 5-5 5M14 5l-4 14',
  EDUCATION: 'M12 5L2 10l10 5 10-5zM6 12v5c3 2.5 9 2.5 12 0v-5M22 10v5',
}

/**
 * L'icone d'un usage, purement decorative (#239).
 *
 * Un usage ajoute en base n'a pas de dessin ici : la tuile s'affiche alors
 * sans icone, plutot que de casser le formulaire (cahier §2.4).
 *
 * @param {{ code: string }} props le code de l'usage, tel que rendu par l'api
 */
export default function IconeUsage({ code }) {
  const trace = TRACES[code]
  if (!trace) return null

  // aria-hidden : le texte de la tuile dit deja tout, un lecteur d'ecran n'a
  // rien a annoncer de plus
  return (
    <svg className="icone" viewBox="0 0 24 24" aria-hidden="true">
      <path d={trace} />
    </svg>
  )
}
