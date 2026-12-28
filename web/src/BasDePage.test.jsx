// le bas de page, affiche seul : aucun serveur a simuler, il ne charge rien
import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import BasDePage from './BasDePage.jsx'

// recopiee expres, au lieu d'etre importee du composant : si l'adresse y devient
// fausse, le test doit le voir
const DEPOT = 'https://github.com/KernGezondDenker/linux-recommendation'

describe('bas de page', () => {
  // level 2 : sous le titre de la page. un lecteur d'ecran permet de sauter de titre
  // en titre, donc d'aller droit a « Vos données » (NF-04)
  it.each(['Le projet', 'Vos données', 'Liens'])('range son texte sous le titre « %s »', titre => {
    render(<BasDePage />)
    expect(screen.getByRole('heading', { level: 2, name: titre })).toBeInTheDocument()
  })

  // name : le texte du lien, tel que l'annonce un lecteur d'ecran
  it.each([
    ['Code source, licence MIT', DEPOT],
    ['Licences des composants', '/licences.txt'],
    ['Signaler un problème', DEPOT + '/issues'],
  ])('le lien « %s » mene a la bonne adresse', (texte, adresse) => {
    render(<BasDePage />)
    expect(screen.getByRole('link', { name: texte })).toHaveAttribute('href', adresse)
  })

  // sans nouvel onglet, le visiteur perdrait ses reponses. on le previent, car
  // ce changement peut desorienter (NF-04)
  it('ouvre chaque lien dans un nouvel onglet, et previent le visiteur', () => {
    render(<BasDePage />)
    for (const lien of screen.getAllByRole('link')) {
      expect(lien).toHaveAttribute('target', '_blank')
      expect(lien).toHaveAttribute('rel', 'noopener noreferrer')
    }
    expect(screen.getByText(/nouvel onglet/)).toBeInTheDocument()
  })

  // la Linux Foundation demande cette mention : une reformulation du bas de page
  // ne doit pas la faire disparaitre
  it('mentionne la marque Linux', () => {
    render(<BasDePage />)
    expect(screen.getByText(/Linux® est une marque déposée de Linus Torvalds/)).toBeInTheDocument()
  })

  // RG-05 : le visiteur sait ce qui est garde. la deuxieme phrase doit rester : le
  // journal d'erreurs de nginx note encore l'adresse IP
  it('explique ce que le site garde des visiteurs', () => {
    render(<BasDePage />)
    const phrase = screen.getByText(/Vos réponses sont enregistrées/)
    expect(phrase).toHaveTextContent('sans nom, compte, cookie ni adresse IP')
    expect(phrase).toHaveTextContent('le serveur peut noter votre adresse IP')
  })

})
