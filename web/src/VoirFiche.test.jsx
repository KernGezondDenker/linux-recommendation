// les tests du bouton « Voir la fiche » (#123). fetch est remplace par une
// fausse fonction : aucun serveur ne tourne pendant les tests
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import VoirFiche from './VoirFiche.jsx'

// deux distributions, et on demande la SECONDE : un composant qui prendrait
// toujours la premiere de la liste echouerait
const CATALOGUE = [
  { id: 1, name: 'Linux Mint', description: 'La fiche de Mint.', desktopEnvironment: 'Cinnamon' },
  { id: 6, name: 'Xubuntu', description: 'La fiche de Xubuntu.', desktopEnvironment: 'Xfce' },
]

beforeEach(() => {
  vi.stubGlobal('fetch', vi.fn(async () => Response.json(CATALOGUE)))
})
afterEach(() => vi.unstubAllGlobals())

const bouton = () => screen.getByRole('button', { name: /la fiche de Xubuntu/ })

describe('VoirFiche', () => {
  it('affiche au clic la fiche de la bonne distribution', async () => {
    const user = userEvent.setup()
    render(<VoirFiche api="" id={6} nom="Xubuntu" />)
    expect(fetch).not.toHaveBeenCalled()     // rien n'est charge avant le clic

    await user.click(bouton())

    // le faux fetch repond a toute adresse : on verifie donc la bonne
    expect(fetch).toHaveBeenCalledWith('/api/v1/distributions')
    expect(await screen.findByText('La fiche de Xubuntu.')).toBeInTheDocument()
    expect(screen.queryByText('La fiche de Mint.')).not.toBeInTheDocument()
    expect(bouton()).toHaveAttribute('aria-expanded', 'true')
  })
})