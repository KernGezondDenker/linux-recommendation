/**
 * Le bandeau du haut de page : le titre, la phrase d'accueil et un dessin.
 *
 * Hors de <main>, sa balise devient le repere « banniere » de la page : un
 * lecteur d'ecran l'annonce et permet d'y sauter directement (NF-04).
 */
export default function Bandeau() {
  return (
    <header className="bandeau">
      <div className="bandeau-contenu">
        <div>
            {/* le ® a la premiere apparition du mot : demande de la Linux Foundation,
                la mention complete est dans BasDePage */}
            <h1>Quelle distribution Linux® pour votre machine&nbsp;?</h1>
            {/* aucun nombre de distributions ici : il deviendrait faux a chaque ajout au
                catalogue. « distribution » est explique, car le visiteur vise ne connait
                pas forcement le mot (cahier §1.4) */}
            <p className="sous-titre">
                Une distribution est une version de Linux. Décrivez votre ordinateur et vos
                usages pour découvrir celles qui vous conviennent, et pourquoi.
            </p>
        </div>
        <Dessin />
      </div>
    </header>
  )
}

// un manchot assis, l'animal embleme de Linux : l'icone « linux » de ProIcons 4.13.7
// (https://github.com/ProCode-Software/proicons), Copyright (c) 2025 ProCode, licence
// MIT. cette licence demande de garder la mention du copyright : ne pas l'enlever.
// currentColor : le trait prend la couleur du texte autour, donc le blanc du bandeau.
// aria-hidden : le dessin decore, le titre dit deja tout
function Dessin() {
  return (
    <svg className="dessin" viewBox="0 0 24 24" fill="none" aria-hidden={true}>
      {/* les yeux, puis le bec */}
      <rect width="1.48" height="1.48" x="12.671" y="5.713" fill="currentColor" rx=".74" />
      <rect width="1.48" height="1.48" x="10.381" y="5.713" fill="currentColor" rx=".74" />
      <path fill="currentColor" d="M11.08 8.272a.6.6 0 0 0-.46.984l1.185 1.423a.6.6 0 0 0 .922 0l1.185-1.423a.6.6 0 0 0-.461-.984z" />
      {/* le corps et les pattes. les retours a la ligne separent des commandes du
          trace, ils ne changent pas le dessin */}
      <path stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"
        d="M14.603 20.846a1.916 1.916 0 0 0 3.253.436l1.852-2.308a.69.69 0 0 0-.193-1.03
           l-1.538-.888
           m-3.374 3.79a5.9 5.9 0 0 1-2.337.476a5.9 5.9 0 0 1-2.453-.526
           m4.79.05a1.92 1.92 0 0 1-.028-1.457l.89-2.29
           m-5.652 3.697a1.916 1.916 0 0 1-2.474 1.074L4.58 20.795a.69.69 0 0 1-.347-.989
           l1.661-2.878a.69.69 0 0 1 .542-.343
           m3.377 4.21a1.92 1.92 0 0 0-.58-2.207l-.02-.017
           m-2.777-1.986a6 6 0 0 1-.125-1.218a5.92 5.92 0 0 1 1.16-3.531
           c.809-1.098 1.588-2.313 1.588-3.677V6.206a3.206 3.206 0 1 1 6.413 0V8.16
           c0 1.364.78 2.58 1.589 3.676a5.93 5.93 0 0 1 1.16 3.532c0 .586-.085 1.153-.244 1.688
           m-11.541-.47a.7.7 0 0 1 .488.15l2.288 1.836
           m8.766-1.516l-1.341-.774a.69.69 0 0 0-.989.348l-.182.47
           m0 0c-.106-2.161-1.498-4.939-3.2-4.939c-1.771 0-3.207 3.007-3.207 5.197
           c0 .423.054.831.153 1.214" />
    </svg>
  )
}
