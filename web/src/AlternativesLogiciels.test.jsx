// les tests de l'ecran des alternatives (#128). comme pour VoirFiche, fetch
// est remplace par une fausse fonction : aucun serveur ne tourne
import { act, render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import AlternativesLogiciels from './AlternativesLogiciels.jsx'

// ce que chaque adresse repond. une adresse absente d'ici repond 404, comme
// le vrai serveur : une faute dans l'adresse fait donc echouer le test
const REPONSES = {
  '/api/v1/applications': [
    { id: 1, name: 'Microsoft Word', category: 'Bureautique', linuxAvailability: 'NONE' },
    { id: 7, name: 'GIMP', category: 'Graphisme', linuxAvailability: 'ALL_DISTROS' },
    { id: 3, name: 'Adobe Photoshop', category: 'Graphisme', linuxAvailability: 'NONE' },
    { id: 10, name: 'Pilote NVIDIA', category: 'Pilote', linuxAvailability: 'DISTRO_SPECIFIC' },
    { id: 24, name: 'Valorant', category: 'Jeux', linuxAvailability: 'NONE' },
    { id: 40, name: 'GCompris', category: 'Éducation', linuxAvailability: 'ALL_DISTROS' },
  ],
  '/api/v1/applications/1/alternatives': [{ id: 5, name: 'LibreOffice Writer' }],
  '/api/v1/applications/3/alternatives': [{ id: 7, name: 'GIMP' }, { id: 8, name: 'Krita' }],
  '/api/v1/applications/7/alternatives': [],
  '/api/v1/applications/10/alternatives': [],
  '/api/v1/applications/24/alternatives': [],
}

beforeEach(() => {
  vi.stubGlobal('fetch', vi.fn(async url =>
    url in REPONSES ? Response.json(REPONSES[url]) : Response.json({}, { status: 404 })))
})
afterEach(() => vi.unstubAllGlobals())

// affiche la rubrique et rend la liste deroulante, une fois chargee
async function afficher() {
  render(<AlternativesLogiciels api="" />)
  return screen.findByLabelText('Votre logiciel')
}

describe('AlternativesLogiciels', () => {
  // #245 : plus de bouton pour ouvrir la rubrique, tout est la des l'arrivee
  it('affiche la rubrique et sa liste sans aucun clic', async () => {
    const liste = await afficher()

    expect(screen.getByText(/n'existent pas sous Linux/)).toBeVisible()
    expect(liste).toBeVisible()
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  // le visiteur doit savoir que la rubrique est en panne, et non la croire vide
  it('previent quand la liste des logiciels ne peut pas etre chargee', async () => {
    fetch.mockResolvedValueOnce(Response.json({}, { status: 500 }))
    render(<AlternativesLogiciels api="" />)

    expect(await screen.findByRole('alert')).toHaveTextContent(/n'a pas pu être chargée/)
    expect(screen.queryByLabelText('Votre logiciel')).not.toBeInTheDocument()
  })

  // #245 : le faux catalogue est volontairement dans le desordre. « Éducation »
  // verifie les accents : un tri ordinaire la placerait apres « Pilote »
  it("range les logiciels par categorie, dans l'ordre alphabetique", async () => {
    const user = userEvent.setup()
    const liste = await afficher()

    const groupes = within(liste).getAllByRole('group')
    expect(groupes.map(g => g.label)).toEqual(['Bureautique', 'Éducation', 'Graphisme', 'Jeux', 'Pilote'])

    const graphisme = within(liste).getByRole('group', { name: 'Graphisme' })
    const noms = within(graphisme).getAllByRole('option').map(o => o.textContent)
    expect(noms).toEqual(['Adobe Photoshop', 'GIMP'])
  })

  // le critere de la tache #128. on cherche des elements de liste (listitem) :
  // GIMP est aussi une option du menu deroulant
  it('affiche les alternatives du logiciel choisi', async () => {
    const user = userEvent.setup()
    const liste = await afficher()

    await user.selectOptions(liste, 'Adobe Photoshop')

    const alternatives = await screen.findAllByRole('listitem')
    expect(alternatives.map(a => a.textContent)).toEqual(['GIMP', 'Krita'])
  })

  // une liste vide est une vraie reponse : on le dit, au lieu de ne rien
  // afficher et de laisser croire a une panne
  it("le dit quand un logiciel absent de Linux n'a pas de remplacant", async () => {
    const user = userEvent.setup()
    const liste = await afficher()

    await user.selectOptions(liste, 'Valorant')

    expect(await screen.findByText(/Aucun autre logiciel/)).toBeInTheDocument()
  })

  // on peut garder ces logiciels : annoncer qu'aucun autre n'est propose sonnerait
  // comme un echec. la reponse est retenue puis envoyee dans act : sans cela, le
  // test passerait avant meme que la phrase ait pu s'afficher
  it.each(['GIMP', 'Pilote NVIDIA'])("n'annonce pas de manque pour %s, qui existe sous Linux", async nom => {
    const user = userEvent.setup()
    const liste = await afficher()
    let repondre
    fetch.mockReturnValueOnce(new Promise(resolve => { repondre = resolve }))

    await user.selectOptions(liste, nom)
    await act(async () => repondre(Response.json([])))

    expect(screen.queryByText(/Aucun autre logiciel/)).not.toBeInTheDocument()
  })

  // juste apres ce choix, il n'y a plus de logiciel, mais ses alternatives sont
  // encore en memoire : une erreur a cet instant viderait toute la page
  it('revient a la liste vide sans planter', async () => {
    const user = userEvent.setup()
    const liste = await afficher()
    await user.selectOptions(liste, 'Valorant')
    await screen.findByText(/Aucun autre logiciel/)

    await user.selectOptions(liste, 'Choisissez un logiciel')

    expect(liste).toBeInTheDocument()
  })

  it('previent quand les alternatives ne peuvent pas etre chargees', async () => {
    const user = userEvent.setup()
    const liste = await afficher()
    // la prochaine reponse du faux serveur sera une panne
    fetch.mockResolvedValueOnce(Response.json({}, { status: 500 }))

    await user.selectOptions(liste, 'Adobe Photoshop')

    expect(await screen.findByText(/n'ont pas pu être chargées/)).toBeInTheDocument()
  })

  // Word d'abord, puis Photoshop : la reponse de Word arrive en DERNIER, et
  // ne doit pas remplacer celle de Photoshop
  it('ignore une reponse arrivee en retard', async () => {
    const user = userEvent.setup()
    const liste = await afficher()
    let repondrePourWord
    fetch.mockReturnValueOnce(new Promise(resolve => { repondrePourWord = resolve }))

    await user.selectOptions(liste, 'Microsoft Word')
    await user.selectOptions(liste, 'Adobe Photoshop')
    await screen.findByText('Krita')
    // act : attend que react ait fini de traiter la reponse
    await act(async () => repondrePourWord(Response.json([{ id: 5, name: 'LibreOffice Writer' }])))

    expect(screen.queryByText('LibreOffice Writer')).not.toBeInTheDocument()
    expect(screen.getByText('Krita')).toBeInTheDocument()
  })

  // #127 : une phrase par valeur de linuxAvailability. it.each lance le meme
  // test une fois par ligne, %s est remplace par le nom du logiciel
  it.each([
    ['Microsoft Word', /n'existe pas sous Linux/],
    ['GIMP', /vous pouvez le garder/],
    ['Pilote NVIDIA', /dépend de la distribution/],
  ])('dit si %s existe sous Linux', async (nom, message) => {
    const user = userEvent.setup()
    const liste = await afficher()

    await user.selectOptions(liste, nom)

    expect(await screen.findByText(message)).toBeInTheDocument()
  })

  // le critere de la tache #127. on verifie aussi l'inverse : un jaune present
  // partout ne mettrait plus rien en evidence
  it('reserve le jaune aux logiciels absents de Linux', async () => {
    const user = userEvent.setup()
    const liste = await afficher()

    await user.selectOptions(liste, 'Microsoft Word')
    expect(await screen.findByText(/n'existe pas sous Linux/)).toHaveClass('avertissement')

    await user.selectOptions(liste, 'GIMP')
    const garder = await screen.findByText(/vous pouvez le garder/)
    expect(garder).toHaveClass('disponible')
    expect(garder).not.toHaveClass('avertissement')
  })

})