// les exigences affichees, dans l'ordre de la fiche. 'nom' est la cle du
// json de l'api, 'libelle' et 'unite' ne sont que du texte affiche
const EXIGENCES = [
  { nom: 'minRamMb', libelle: 'Mémoire vive minimale', unite: 'Mo' },
  { nom: 'recommendedRamMb', libelle: 'Mémoire vive recommandée', unite: 'Mo' },
  { nom: 'minStorageGb', libelle: 'Stockage minimal', unite: 'Go' },
  { nom: 'minCpuMhz', libelle: 'Fréquence minimale du processeur', unite: 'MHz' },
  { nom: 'minCpuCores', libelle: 'Nombre minimal de cœurs', unite: '' },
]

// null veut dire « le projet ne publie pas cette exigence » (§6.2). on le
// dit : afficher 0, ou rien, laisserait croire qu'il n'y a pas d'exigence.
// trim() retire l'espace finale quand il n'y a pas d'unite
function formater(valeur, unite) {
  if (valeur == null) return 'Non publié par le projet'
  return `${valeur.toLocaleString('fr-FR')} ${unite}`.trim()
}

/**
 * La fiche descriptive d'une distribution (F5, tache #123).
 *
 * Elle ne fait qu'afficher : c'est VoirFiche qui charge le catalogue et
 * choisit la fiche a montrer. on peut donc la tester sans serveur.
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
        <div>
          <dt>Environnement de bureau</dt>
          <dd>{distribution.desktopEnvironment}</dd>
        </div>
        {EXIGENCES.map(e => (
          <div key={e.nom}>
            <dt>{e.libelle}</dt>
            <dd>{formater(distribution[e.nom], e.unite)}</dd>
          </div>
        ))}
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