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

// on lit la valeur A COTE de son intitule : deux exigences interverties
// afficheraient les bons nombres au mauvais endroit
const valeurDe = libelle => screen.getByText(libelle).nextElementSibling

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

  it('affiche chaque exigence avec son unite', () => {
    render(<FicheDistribution distribution={MINT} />)
    expect(valeurDe('Mémoire vive minimale')).toHaveTextContent('2 Go')
    expect(valeurDe('Stockage minimal')).toHaveTextContent('20 Go')
    expect(valeurDe('Nombre minimal de cœurs')).toHaveTextContent('2')
  })

  // MINT ne couvre ni la virgule, ni les deux exigences qu'elle laisse a null.
  // les valeurs sont celles du catalogue : antiX, Ubuntu Studio et Fedora
  it.each([
    ['minRamMb', 512, '0,5 Go', 'Mémoire vive minimale'],
    ['recommendedRamMb', 16384, '16 Go', 'Mémoire vive recommandée'],
    ['minCpuMhz', 2000, '2 GHz', 'Fréquence minimale du processeur'],
  ])('%s : %s devient « %s »', (nom, valeur, attendu, libelle) => {
    render(<FicheDistribution distribution={{ ...MINT, [nom]: valeur }} />)
    expect(valeurDe(libelle)).toHaveTextContent(attendu)
  })

  it('signale une exigence que le projet ne publie pas', () => {
    render(<FicheDistribution distribution={MINT} />)
    expect(screen.getAllByText('Non publié par le projet')).toHaveLength(2)
  })
})
