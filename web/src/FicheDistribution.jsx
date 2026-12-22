/**
 * La fiche descriptive d'une distribution (F5, tache #123).
 *
 * Elle ne fait qu'afficher : c'est App qui charge le catalogue et choisit
 * la fiche a montrer. on peut donc la tester sans serveur.
 *
 * @param {{ distribution: object }} props un element de GET /api/v1/distributions
 */
export default function FicheDistribution({ distribution }) {
  return (
    <div className="fiche">
      <p>{distribution.description}</p>
      {/* dl : une liste « terme, valeur ». un lecteur d'ecran annonce
          chaque valeur avec son intitule */}
      <dl>
        <dt>Environnement de bureau</dt>
        <dd>{distribution.desktopEnvironment}</dd>
      </dl>
      {/* le lien peut manquer : la colonne accepte null. nouvel onglet,
          sinon l'utilisateur perdrait ses resultats, et on le previent.
          noopener noreferrer : le site ouvert n'a aucun acces a notre page */}
      {distribution.websiteUrl && (
        <a href={distribution.websiteUrl} target="_blank" rel="noopener noreferrer">
          Site officiel de {distribution.name} (nouvel onglet)
        </a>
      )}
    </div>
  )
}