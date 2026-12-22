// les tests du formulaire, vus par l'utilisateur : on cherche un champ par son
// etiquette et un bouton par son texte, jamais par une classe css. ils
// survivent donc a une reecriture du composant qui ne change rien a l'ecran
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App.jsx'
import { CHAMPS } from './validation.js'

// la reponse simulee de /api/v1/use-cases, au format { code, label } de l'api
const USAGES = [
  { code: 'OFFICE', label: 'Bureautique' },
  { code: 'CREATIVE', label: 'Création' },
]

const boutonEnvoi = () => screen.getByRole('button', { name: 'Obtenir une recommandation' })

// aucun serveur ne tourne pendant les tests : on remplace fetch par une fausse
// fonction qui repond toujours les memes usages. remise en place apres chaque
// test, pour qu'un test ne depende jamais du precedent
beforeEach(() => {
  vi.stubGlobal('fetch', vi.fn(async () => Response.json(USAGES)))
})
afterEach(() => vi.unstubAllGlobals())

// affiche le formulaire et attend qu'il soit pret : le bouton reste desactive
// tant que les usages ne sont pas arrives de l'api
async function afficher() {
  render(<App />)
  await waitFor(() => expect(boutonEnvoi()).toBeEnabled())
}

describe('affichage du formulaire', () => {
  // getByLabelText ne trouve un champ que si son etiquette lui est reliee : le
  // test protege aussi le lecteur d'ecran. le libelle vient de CHAMPS, pour
  // qu'une simple reformulation ne casse pas le test
  it.each(CHAMPS)('affiche le champ $nom', async ({ libelle }) => {
    await afficher()
    expect(screen.getByLabelText(libelle)).toBeInTheDocument()
  })

  // presence seulement, pas l'etat coche : la valeur par defaut est un choix
  // qui peut changer sans que l'affichage soit casse
  it.each(['Carte graphique NVIDIA', 'Processeur 32 bits uniquement'])('affiche la case %s', async etiquette => {
    await afficher()
    expect(screen.getByLabelText(etiquette)).toBeInTheDocument()
  })

  // les usages ne sont pas ecrits dans le front : ils viennent du catalogue
  it("affiche les usages recus de l'api", async () => {
    await afficher()
    for (const usage of USAGES) {
      expect(screen.getByLabelText(usage.label)).toBeInTheDocument()
    }
  })
})

// retrouve un champ par sa cle : le libelle affiche peut changer, pas la cle
const champ = nom => screen.getByLabelText(CHAMPS.find(c => c.nom === nom).libelle)

const OBLIGATOIRE = 'Ce champ est obligatoire.'

describe("saisie et message d'erreur", () => {
  // pas de reproche pendant la frappe : vider un champ est souvent la premiere
  // etape pour y taper une autre valeur
  it('attend la sortie du champ pour afficher le message', async () => {
    const user = userEvent.setup()
    await afficher()

    await user.clear(champ('ramMb'))
    expect(screen.queryByText(OBLIGATOIRE)).not.toBeInTheDocument()

    await user.tab()
    expect(champ('ramMb')).toBeInvalid()
    // le message doit etre RELIE au champ, pas seulement visible : c'est ce lien
    // que lit le lecteur d'ecran. stringContaining et non le texte exact, car la
    // description peut contenir aussi une aide (#197)
    expect(champ('ramMb')).toHaveAccessibleDescription(expect.stringContaining(OBLIGATOIRE))
  })

  // un message qui resterait apres la correction ferait douter d'une valeur juste
  it('retire le message quand la valeur est corrigee', async () => {
    const user = userEvent.setup()
    await afficher()

    await user.clear(champ('ramMb'))
    await user.tab()
    // sans cette ligne, le test passerait aussi si le message n'apparaissait jamais
    expect(screen.getByText(OBLIGATOIRE)).toBeInTheDocument()

    await user.type(champ('ramMb'), '4096')
    expect(screen.queryByText(OBLIGATOIRE)).not.toBeInTheDocument()
    expect(champ('ramMb')).toBeValid()
  })

  // deux champs en erreur, pour verifier que le curseur va bien au PREMIER
  it("bloque l'envoi et place le curseur sur le premier champ en erreur", async () => {
    const user = userEvent.setup()
    await afficher()

    await user.clear(champ('storageGb'))
    await user.clear(champ('cpuMhz'))
    await user.click(boutonEnvoi())

    expect(champ('storageGb')).toHaveFocus()
    // un seul appel : celui qui a charge les usages. un second voudrait dire que
    // la requete de recommandation est partie malgre les erreurs
    expect(fetch).toHaveBeenCalledTimes(1)
  })
})