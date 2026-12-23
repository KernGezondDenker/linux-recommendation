// les tests de la fiche (#123), sans serveur : on lui donne une fausse
// distribution et on regarde ce qui s'affiche
import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import FicheDistribution from './FicheDistribution.jsx'

const MINT = {
  id: 1, name: 'Linux Mint', description: 'Une description de test.',
  websiteUrl: 'https://linuxmint.com/', desktopEnvironment: 'Cinnamon',
  minRamMb: 2048, recommendedRamMb: null, minStorageGb: 20, minCpuMhz: null, minCpuCores: 2,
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

  // on lit la valeur A COTE de son intitule : deux exigences interverties
  // afficheraient les bons nombres au mauvais endroit
  it('affiche chaque exigence avec son unite', () => {
    render(<FicheDistribution distribution={MINT} />)
    const valeurDe = libelle => screen.getByText(libelle).nextElementSibling
    expect(valeurDe('Mémoire vive minimale')).toHaveTextContent('2 048 Mo')
    expect(valeurDe('Stockage minimal')).toHaveTextContent('20 Go')
    expect(valeurDe('Nombre minimal de cœurs')).toHaveTextContent('2')
  })

  it('signale une exigence que le projet ne publie pas', () => {
    render(<FicheDistribution distribution={MINT} />)
    expect(screen.getAllByText('Non publié par le projet')).toHaveLength(2)
  })
})
