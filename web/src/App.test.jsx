// les tests du formulaire, vus par l'utilisateur : on cherche un champ par son
// etiquette et un bouton par son texte, jamais par une classe css. ils
// survivent donc a une reecriture du composant qui ne change rien a l'ecran
import { render, screen, waitFor } from '@testing-library/react'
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