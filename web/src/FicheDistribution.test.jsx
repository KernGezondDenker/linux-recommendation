// les tests de la fiche (#123), sans serveur : on lui donne une fausse
// distribution et on regarde ce qui s'affiche
import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import FicheDistribution from './FicheDistribution.jsx'

const MINT = {
  id: 1, name: 'Linux Mint', description: 'Une description de test.',
  websiteUrl: 'https://linuxmint.com/', desktopEnvironment: 'Cinnamon',
}

describe('FicheDistribution', () => {
  it('affiche la description et le bureau', () => {
    render(<FicheDistribution distribution={MINT} />)
    expect(screen.getByText('Une description de test.')).toBeInTheDocument()
    expect(screen.getByText('Cinnamon')).toBeInTheDocument()
  })

  it('affiche le lien officiel', () => {
    render(<FicheDistribution distribution={MINT} />)
    expect(screen.getByRole('link', { name: /Site officiel de Linux Mint/ }))
      .toHaveAttribute('href', 'https://linuxmint.com/')
  })

  // on cherche le TEXTE et non le role : un <a> sans adresse n'a pas le role
  // link, le test passerait donc meme si le texte restait affiche
  it("n'affiche aucun lien quand il manque", () => {
    render(<FicheDistribution distribution={{ ...MINT, websiteUrl: null }} />)
    expect(screen.queryByText(/Site officiel/)).not.toBeInTheDocument()
  })
})