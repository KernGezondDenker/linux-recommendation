// l'adresse du depot, ecrite une seule fois : deux liens en dependent
const DEPOT = 'https://github.com/KernGezondDenker/linux-recommendation'

// licences.txt est dans public/, que Vite copie a la racine du site : son adresse
// commence donc par / et ne cite pas public
const LIENS = [
  { texte: 'Code source, licence MIT', adresse: DEPOT },
  { texte: 'Licences des composants', adresse: '/licences.txt' },
  { texte: 'Signaler un problème', adresse: DEPOT + '/issues' },
]

/**
 * Le bas de page : la nature du projet, ses limites et les liens utiles.
 *
 * Hors de <main>, sa balise devient le repere « informations » de la page : un
 * lecteur d'ecran l'annonce et permet d'y sauter directement (NF-04).
 */
export default function BasDePage() {
  return (
    <footer className="bas-de-page">
      <div className="bas-de-page-contenu">
        <div className="colonnes">
          <div>
            <h2>Le projet</h2>
            {/* les noms sont ceux du fichier LICENSE */}
            <p>
              Projet de Bachelier en informatique de Mucahit Gursever et Martin Buchet,
              gratuit et sans but commercial.
            </p>
          </div>
          <div>
            <h2>Vos données</h2>
            {/* RG-05 : ni la base ni les journaux d'acces ne gardent l'adresse IP. seul le
                journal d'erreurs de nginx la note, et nginx ne permet pas de l'en retirer.
                ne pas ecrire « aucune donnee personnelle » (docs/securite.md) */}
            <p>
              Vos réponses sont enregistrées pour des statistiques, sans nom, compte, cookie ni
              adresse IP. En cas d'erreur technique, le serveur peut noter votre adresse IP dans
              son journal.
            </p>
          </div>
          <div>
            <h2>Liens</h2>
            {/* dit une seule fois pour les trois liens, plutot que repete dans chacun */}
            <p>Ils s'ouvrent dans un nouvel onglet&nbsp;:</p>
            <ul>
              {/* nouvel onglet, sinon le visiteur perdrait ses reponses.
                  meme choix que le lien officiel de FicheDistribution */}
              {LIENS.map(lien => (
                <li key={lien.adresse}>
                  <a href={lien.adresse} target="_blank" rel="noopener noreferrer">
                    {lien.texte}
                  </a>
                </li>
              ))}
            </ul>
          </div>
        </div>

        {/* hors des colonnes : c'est un conseil, pas une rubrique de plus */}
        <p className="avant-installer">
          <strong>Avant d'installer Linux&nbsp;:</strong> sauvegardez vos fichiers. Les
          recommandations sont données à titre indicatif.
        </p>

        {/* la mention de la marque est demandee par la Linux Foundation, meme pour
            un simple usage du mot */}
        <p className="mentions">
          Site indépendant, sans lien avec les distributions citées. Linux® est une marque
          déposée de Linus Torvalds aux États-Unis et dans d'autres pays.
        </p>
      </div>
    </footer>
  )
}
