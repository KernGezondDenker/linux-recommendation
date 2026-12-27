// les tests du formulaire, vus par l'utilisateur : on cherche un champ par son
// etiquette et un bouton par son texte, jamais par une classe css. ils
// survivent donc a une reecriture du composant qui ne change rien a l'ecran
import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App.jsx'
import { AIDES_CASES, CHAMPS } from './validation.js'

// la rubrique des logiciels a ses propres tests. ici, seul son titre compte : elle
// charge sa liste des l'arrivee, et cet appel fausserait le nombre d'appels a fetch
// verifie dans ce fichier (#245)
vi.mock('./AlternativesLogiciels.jsx', () => ({
  default: () => <h2>Vos logiciels sous Linux</h2>,
}))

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
  // jsdom ne calcule aucune position et ne fournit pas scrollIntoView : une
  // fausse fonction le remplace, neuve a chaque test. elle ne fait rien, mais
  // elle retient ses appels (#240)
  Element.prototype.scrollIntoView = vi.fn()
})

afterEach(() => vi.unstubAllGlobals())

// affiche le formulaire et attend qu'il soit pret : le bouton reste desactive
// tant que les usages ne sont pas arrives de l'api
async function afficher() {
  render(<App />)
  await waitFor(() => expect(boutonEnvoi()).toBeEnabled())
}

describe('affichage du formulaire', () => {
  // un seul h1 : getByRole echoue s'il en trouve deux, donc si l'ancien titre est
  // reste dans App. hors de main, sinon <header> perd son role de banniere (#244)
  it('affiche un seul titre de page, dans le bandeau et hors du contenu principal', async () => {
    await afficher()
    const titre = screen.getByRole('heading', { level: 1 })
    expect(screen.getByRole('banner')).toContainElement(titre)
    expect(screen.getByRole('main')).not.toContainElement(titre)
  })

  // place dans main, <footer> perdrait son role de bas de page. getByRole ne suffit
  // pas a le voir : jsdom lui laisse ce role partout, contrairement a un navigateur
  it('affiche le bas de page hors du contenu principal', async () => {
    await afficher()
    const basDePage = screen.getByRole('contentinfo')
    expect(screen.getByRole('main')).not.toContainElement(basDePage)
  })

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

  // le numero fait partie du nom du groupe : un lecteur d'ecran l'annonce,
  // et le visiteur sait ou il en est (#239)
  it('numerote les deux etapes du formulaire', async () => {
    await afficher()
    expect(screen.getByRole('group', { name: '1. Votre profil' })).toBeInTheDocument()
    expect(screen.getByRole('group', { name: '2. Votre matériel' })).toBeInTheDocument()
  })

  // chaque case est cherchee DANS son groupe : un lecteur d'ecran annonce alors
  // la question avec la case, pas seulement « Bureautique, case a cocher » (#152)
  it('relie chaque intitule a ses cases', async () => {
    await afficher()

    const usages = screen.getByRole('group', { name: 'Vos usages (au moins un)' })
    for (const usage of USAGES) {
      expect(within(usages).getByRole('checkbox', { name: usage.label })).toBeInTheDocument()
    }

    const rapidite = screen.getByRole('group', { name: 'Priorité à la rapidité (facultatif)' })
    expect(within(rapidite).getAllByRole('checkbox')).toHaveLength(1)
  })
})

// retrouve un champ par sa cle : le libelle affiche peut changer, pas la cle
const champ = nom => screen.getByLabelText(CHAMPS.find(c => c.nom === nom).libelle)

// un formulaire complet, comme le laisserait un visiteur (#237). un test qui
// envoie part d'ici, puis ne change que ce qu'il etudie
async function afficherRempli(user) {
  await afficher()

  const machine = { ramMb: '8', storageGb: '256', cpuMhz: '2,4', cpuCores: '4' }
  for (const [nom, valeur] of Object.entries(machine)) {
    await user.clear(champ(nom))
    await user.type(champ(nom), valeur)
  }

  await user.selectOptions(screen.getByLabelText('Votre niveau'), '2')

  for (const usage of USAGES) {
    const tuile = screen.getByLabelText(usage.label)
    // un clic sur une case deja cochee la decocherait
    if (!tuile.checked) await user.click(tuile)
  }
}

const OBLIGATOIRE = 'Ce champ est obligatoire.'

describe("saisie et message d'erreur", () => {

  // le critere de la tache #237. toutes les cases, y compris celles qu'on
  // ajouterait plus tard : aucune ne doit etre cochee d'avance
  it("n'a rien de rempli a l'ouverture", async () => {
    await afficher()

    expect(screen.getByLabelText('Votre niveau')).toHaveValue('')
    for (const c of screen.getAllByRole('checkbox')) expect(c).not.toBeChecked()
    for (const { nom, exemple } of CHAMPS) {
      expect(champ(nom)).toHaveValue('')
      expect(champ(nom)).toHaveAttribute('placeholder', `Ex. : ${exemple}`)
    }
  })

  it('signale tout ce qui manque et place le focus sur le niveau', async () => {
    const user = userEvent.setup()
    await afficher()

    await user.click(boutonEnvoi())

    expect(screen.getByLabelText('Votre niveau')).toHaveFocus()
    expect(screen.getByLabelText('Votre niveau')).toHaveAccessibleDescription('Choisissez votre niveau.')
    expect(screen.getByText('Cochez au moins un usage.')).toBeInTheDocument()
    expect(screen.getAllByText(OBLIGATOIRE)).toHaveLength(CHAMPS.length)
    expect(fetch).toHaveBeenCalledTimes(1)
  })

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
    await afficherRempli(user)

    await user.clear(champ('ramMb'))
    await user.tab()
    // sans cette ligne, le test passerait aussi si le message n'apparaissait jamais
    expect(screen.getByText(OBLIGATOIRE)).toBeInTheDocument()

    await user.type(champ('ramMb'), '4')
    expect(screen.queryByText(OBLIGATOIRE)).not.toBeInTheDocument()
    expect(champ('ramMb')).toBeValid()
  })

  // deux champs en erreur, pour verifier que le curseur va bien au PREMIER
  it("bloque l'envoi et place le curseur sur le premier champ en erreur", async () => {
    const user = userEvent.setup()
    await afficherRempli(user)

    await user.clear(champ('storageGb'))
    await user.clear(champ('cpuMhz'))
    await user.click(boutonEnvoi())

    expect(champ('storageGb')).toHaveFocus()
    // un seul appel : celui qui a charge les usages. un second voudrait dire que
    // la requete de recommandation est partie malgre les erreurs
    expect(fetch).toHaveBeenCalledTimes(1)
  })

  // #237 : les usages sont plusieurs cases, le focus va donc a la premiere
  it('reclame un usage et place le focus sur la premiere tuile', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    for (const usage of USAGES) await user.click(screen.getByLabelText(usage.label))

    await user.click(boutonEnvoi())

    expect(screen.getByLabelText('Bureautique')).toHaveFocus()
    // le message est relie au GROUPE : le lecteur d'ecran le lit avec la question
    expect(screen.getByRole('group', { name: /Vos usages/ }))
      .toHaveAccessibleDescription('Cochez au moins un usage.')
    expect(fetch).toHaveBeenCalledTimes(1)
  })
})

// le bouton d'aide d'un champ. une fonction et non un texte : son nom finit par
// le libelle, qu'on lit dans CHAMPS pour ne pas le recopier ici
const boutonAide = nom => {
  const { libelle } = CHAMPS.find(c => c.nom === nom)
  return screen.getByRole('button', { name: n => n.endsWith(libelle) })
}

describe('aides depliables', () => {
  // le critere de la tache #238 : fermee, mais toujours lue avec son champ
  it.each(CHAMPS)("ferme l'aide du champ $nom, sans la detacher de lui", async ({ nom, aide }) => {
    await afficher()
    expect(boutonAide(nom)).toHaveAttribute('aria-expanded', 'false')
    expect(champ(nom)).toHaveAccessibleDescription(aide)
  })

  // les deux cases ne sont pas dans CHAMPS : leur aide est branchee a part
  it.each([
    ['Carte graphique NVIDIA', AIDES_CASES.hasProprietaryGpu],
    ['Processeur 32 bits uniquement', AIDES_CASES.is32bitOnly],
  ])("ferme l'aide de la case %s, sans la detacher d'elle", async (etiquette, aide) => {
    await afficher()
    const bouton = screen.getByRole('button', { name: `Comment le savoir\u00A0? ${etiquette}` })
    expect(bouton).toHaveAttribute('aria-expanded', 'false')
    expect(screen.getByLabelText(etiquette)).toHaveAccessibleDescription(aide)
  })

  // le visiteur est dans un champ vide et cherche l'aide du suivant : pas de
  // reproche, sinon le message decalerait le bouton pendant le clic
  it('ouvre une seule aide, sans reprocher le champ vide', async () => {
    const user = userEvent.setup()
    await afficher()

    await user.click(champ('ramMb'))
    await user.click(boutonAide('storageGb'))

    expect(boutonAide('storageGb')).toHaveAttribute('aria-expanded', 'true')
    expect(boutonAide('ramMb')).toHaveAttribute('aria-expanded', 'false')
    expect(screen.queryByText(OBLIGATOIRE)).not.toBeInTheDocument()
  })
})

// la reponse simulee de /api/v1/recommendations, au format du record
// RecommendationResponse cote java
const RECOMMANDATION = {
  fallbackApplied: false,
  results: [{ distributionId: 1, name: 'Linux Mint', score: 82, reasons: ['Convient à votre niveau'] }],
}

// trois distributions, comme en rend le moteur : deja triees par score. les
// distributionId ne suivent PAS le rang, expres : un code qui afficherait l'id a
// la place du rang ferait echouer le test
const TROIS_RESULTATS = {
  fallbackApplied: false,
  results: [
    { distributionId: 8, name: 'Manjaro', score: 84, reasons: ['Bien adaptée pour : bureautique.'] },
    { distributionId: 1, name: 'Linux Mint', score: 76, reasons: ['Convient à votre niveau'] },
    { distributionId: 5, name: 'Xubuntu', score: 72, reasons: ['Convient à votre niveau'] },
  ],
}

describe('envoi du formulaire', () => {
  // le formulaire garde du TEXTE, le serveur attend des nombres : la conversion
  // se fait a l'envoi, et rien a l'ecran ne montrerait qu'elle a disparu
  it('envoie des nombres et des booleens, pas du texte', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json(RECOMMANDATION))

    await user.clear(champ('ramMb'))
    await user.type(champ('ramMb'), '15,8')
    await user.click(screen.getByLabelText('Processeur 32 bits uniquement'))
    await user.click(boutonEnvoi())

    // calls[0] est le chargement des usages, calls[1] notre envoi
    const [url, options] = fetch.mock.calls[1]
    expect(url).toBe('/api/v1/recommendations')
    expect(options.method).toBe('POST')
    // toMatchObject ignore les cles non citees : le test porte sur le materiel
    expect(JSON.parse(options.body)).toMatchObject({
      ramMb: 16179,
      storageGb: 256,
      cpuMhz: 2400,
      cpuCores: 4,
      is32bitOnly: true,
      // un booleen, sans dire lequel : la valeur par defaut est un choix qui
      // peut changer sans que l'envoi soit casse
      hasProprietaryGpu: expect.any(Boolean),
    })
  })

  // de vraies cases sous les tuiles (#239) : la barre d'espace doit les cocher,
  // et le moteur doit recevoir exactement ce qui est affiche
  it('decoche un usage au clavier et envoie les autres', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json(RECOMMANDATION))

    screen.getByLabelText('Bureautique').focus()
    await user.keyboard(' ')
    expect(screen.getByLabelText('Bureautique')).not.toBeChecked()

    await user.click(boutonEnvoi())
    // calls[0] est le chargement des usages, calls[1] notre envoi
    const corps = JSON.parse(fetch.mock.calls[1][1].body)
    expect(corps.selectedUseCases).toEqual(['CREATIVE'])
  })

  it('affiche les distributions recommandees', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json(RECOMMANDATION))

    await user.click(boutonEnvoi())

    expect(await screen.findByRole('heading', { name: 'Linux Mint' })).toBeInTheDocument()
    // RG-03 : le motif affiche est celui du moteur, au mot pres
    expect(screen.getByText('Convient à votre niveau')).toBeInTheDocument()
  })

  // le critere de la tache #123 : un clic sur un resultat affiche sa fiche
  it("ouvre la fiche d'une distribution recommandee", async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json(RECOMMANDATION))
    await user.click(boutonEnvoi())

    fetch.mockResolvedValueOnce(Response.json([{ id: 1, name: 'Linux Mint', description: 'La fiche de Mint.' }]))
    await user.click(await screen.findByRole('button', { name: 'Voir la fiche de Linux Mint' }))

    expect(await screen.findByText('La fiche de Mint.')).toBeInTheDocument()
  })


  // le filet de securite : si les bornes du front et du serveur divergent un
  // jour, l'utilisateur doit savoir pourquoi rien ne s'affiche
  it('explique un refus du serveur', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json({}, { status: 400 }))

    await user.click(boutonEnvoi())

    expect(await screen.findByRole('alert')).toHaveTextContent('Une valeur saisie est hors bornes.')
    // le bouton redevient utilisable : on peut corriger et renvoyer
    expect(boutonEnvoi()).toBeEnabled()
  })

  // #251 : une panne doit donner une phrase claire, jamais « Failed to fetch » ni un
  // code http. deux cas, car ils echouent autrement : un serveur en erreur repond
  // quand meme, un reseau coupe fait echouer fetch lui-meme
  it.each([
    ['serveur en erreur', () => fetch.mockResolvedValueOnce(Response.json({}, { status: 500 }))],
    ['reseau coupe', () => fetch.mockRejectedValueOnce(new TypeError('Failed to fetch'))],
  ])('dit quoi faire en cas de panne (%s)', async (_cas, preparerPanne) => {
    const user = userEvent.setup()
    await afficherRempli(user)
    // apres afficherRempli : le chargement des usages appelle deja fetch
    preparerPanne()

    await user.click(boutonEnvoi())

    expect(await screen.findByRole('alert')).toHaveTextContent("La recommandation n'a pas pu être calculée")
    // le bouton redevient utilisable : on peut reessayer
    expect(boutonEnvoi()).toBeEnabled()
  })

  // #231 : les resultats s'affichent sous le bouton, souvent sous l'ecran : c'est
  // le focus qui y amene l'utilisateur. avec le repli RG-01, un avertissement s'ajoute sous le titre :
  // le focus doit aller au titre quand meme.
  // jsdom ne calcule aucune position : ce test prouve le focus, pas le defilement
  it.each([
    ['cas normal', RECOMMANDATION],
    ['repli RG-01', { ...RECOMMANDATION, fallbackApplied: true }],
  ])('place le focus sur le titre des resultats (%s)', async (_cas, reponse) => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json(reponse))

    await user.click(boutonEnvoi())

    const titre = await screen.findByRole('heading', { name: 'Résultats' })
    // l'effet se joue juste apres l'affichage : on lui laisse le temps
    await waitFor(() => expect(titre).toHaveFocus())
  })

  // #231 : le message s'affiche sous le bouton, donc parfois sous l'ecran
  it("place le focus sur le message d'erreur du serveur", async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json({}, { status: 500 }))

    await user.click(boutonEnvoi())

    const message = await screen.findByRole('alert')
    await waitFor(() => expect(message).toHaveFocus())
  })

  // #240 : la reponse suit les questions, et le repertoire des logiciels reste en
  // dernier. les autres tests verifient que les resultats existent, pas leur
  // place : sans celui-ci, ils pourraient remonter sans que rien n'echoue
  it('affiche les resultats entre le bouton et les logiciels', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json(RECOMMANDATION))

    await user.click(boutonEnvoi())

    const titre = await screen.findByRole('heading', { name: 'Résultats' })
    const logiciels = screen.getByRole('heading', { name: 'Vos logiciels sous Linux' })

    // le titre vient apres le bouton
    expect(boutonEnvoi().compareDocumentPosition(titre) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy()
    // les logiciels viennent apres le titre
    expect(titre.compareDocumentPosition(logiciels) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy()
  })

  // l'utilisateur remonte, change une valeur et renvoie : le titre doit
  // reprendre le focus a chaque reponse, pas seulement a la premiere
  it('replace le focus sur le titre au second envoi', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)

    for (let envoi = 1; envoi <= 2; envoi++) {
      // une reponse neuve a chaque tour : son contenu ne se lit qu'une fois
      fetch.mockResolvedValueOnce(Response.json(RECOMMANDATION))
      // le clic prend le focus : le titre doit donc vraiment le recuperer
      await user.click(boutonEnvoi())
      await waitFor(() => expect(screen.getByRole('heading', { name: 'Résultats' })).toHaveFocus())
      // un defilement par reponse, au second envoi comme au premier (#240)
      expect(Element.prototype.scrollIntoView).toHaveBeenCalledTimes(envoi)
    }
  })

  // #240 : focus() ne defile pas si le titre est deja visible en bas de l'ecran,
  // et la premiere carte resterait coupee. jsdom ne mesure rien : ce test prouve
  // que le defilement est demande sur le bon element, pas la position obtenue
  it("fait defiler la page jusqu'au titre des resultats", async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json(RECOMMANDATION))

    await user.click(boutonEnvoi())

    const titre = await screen.findByRole('heading', { name: 'Résultats' })
    // l'effet donne le focus puis defile : une fois le focus la, tout est joue
    await waitFor(() => expect(titre).toHaveFocus())
    expect(Element.prototype.scrollIntoView.mock.contexts).toEqual([titre])
  })

  // #232 : le rang et l'echelle sont ecrits, et une seule carte est recommandee.
  // les textes attendus sont ecrits en dur : les recalculer avec i + 1 reprendrait
  // le calcul du composant, et une erreur s'y repeterait sans etre vue
  it('affiche le rang et le score sur 100, et recommande la premiere', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json(TROIS_RESULTATS))

    await user.click(boutonEnvoi())

    const cartes = await screen.findAllByRole('article')
    expect(cartes).toHaveLength(3)
    expect(cartes[0]).toHaveTextContent('N° 1, notre recommandation')
    expect(cartes[0]).toHaveTextContent('84 / 100')
    expect(cartes[1]).toHaveTextContent('N° 2')
    expect(cartes[2]).toHaveTextContent('N° 3')
    expect(screen.getAllByText(/notre recommandation/)).toHaveLength(1)
  })

  // RG-01 : recommander une distribution juste sous « nous ne pouvons pas garantir »
  // se contredirait. le rang reste affiche : c'est l'ordre du moteur
  it('ne recommande aucune distribution avec le repli RG-01', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json({ ...TROIS_RESULTATS, fallbackApplied: true }))

    await user.click(boutonEnvoi())

    // attendre d'abord un element present : sans lui, le test passerait aussi si
    // aucun resultat ne s'affichait
    expect(await screen.findByText('N° 1')).toBeInTheDocument()
    expect(screen.queryByText(/notre recommandation/)).not.toBeInTheDocument()
  })

  // RG-01 : le repli se declenche aussi quand Manjaro ou Gentoo passent les filtres
  // sans publier de minimum. le texte doit donc dire « on ne peut pas garantir », et
  // jamais « aucune ne satisfait ». on verifie les deux idees, pas toute la phrase :
  // une virgule deplacee ne doit pas faire echouer le test
  it('previent sans rien affirmer de faux avec le repli RG-01', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json({ ...TROIS_RESULTATS, fallbackApplied: true }))

    await user.click(boutonEnvoi())

    const avertissement = await screen.findByRole('alert')
    expect(avertissement).toHaveTextContent("Nous ne pouvons pas garantir")
    expect(avertissement).toHaveTextContent("dont l'éditeur ne publie pas de minimum")
  })

  // l'inverse : un avertissement toujours visible ferait douter d'un bon resultat.
  // on attend d'abord les cartes : sans elles, le test passerait aussi si la
  // reponse n'etait pas encore affichee
  it("n'affiche pas l'avertissement sans le repli RG-01", async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json(TROIS_RESULTATS))

    await user.click(boutonEnvoi())

    expect(await screen.findAllByRole('article')).toHaveLength(3)
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

})

// la reponse simulee de /api/v1/hardware/parse-dxdiag, au format du record
// DetectedHardware cote java. storageGb null : absent du rapport
const MATERIEL = {
  ramMb: 32768, storageGb: null, cpuMhz: 3400, cpuCores: 16, cpuCoresAreLogical: true,
  is32bitOnly: false, hasProprietaryGpu: false,
}

describe('import du rapport DxDiag', () => {
  const zone = () => screen.getByLabelText('Rapport DxDiag (facultatif)')
  const boutonLire = () => screen.getByRole('button', { name: 'Remplir les champs' })
  const boutonDxDiag = () => screen.getByRole('button', { name: 'Remplir automatiquement avec DxDiag' })

  // paste et non type : c'est le vrai geste, et type jouerait chaque touche
  // le bloc est replie au depart : on l'ouvre, comme le visiteur (#239)
  async function coller(user, texte) {
    await user.click(boutonDxDiag())
    await user.click(zone())
    await user.paste(texte)
    await user.click(boutonLire())
  }

  // au clavier et non a la souris : c'est le cas le plus facile a casser (NF-04)
  it('ouvre et referme le bloc DxDiag au clavier', async () => {
    const user = userEvent.setup()
    await afficher()
    expect(boutonDxDiag()).toHaveAttribute('aria-expanded', 'false')
    expect(zone()).not.toBeVisible()

    boutonDxDiag().focus()
    await user.keyboard('{Enter}')
    expect(boutonDxDiag()).toHaveAttribute('aria-expanded', 'true')
    expect(zone()).toBeVisible()

    await user.keyboard('{Enter}')
    expect(boutonDxDiag()).toHaveAttribute('aria-expanded', 'false')
    expect(zone()).not.toBeVisible()

    // un seul appel, celui des usages : ouvrir le bloc n'envoie pas le formulaire
    expect(fetch).toHaveBeenCalledTimes(1)
  })

  // us #83 : les etapes du tutoriel, dans l'ordre ou on les suit. on cherche les
  // mots que l'utilisateur doit retrouver sous Windows, pas les phrases entieres
  it('explique comment obtenir le rapport, avant la zone de collage', async () => {
    const user = userEvent.setup()
    await afficher()
    await user.click(boutonDxDiag())

    const tutoriel = screen.getByRole('list', { name: /rapport DxDiag/ })
    const etapes = within(tutoriel).getAllByRole('listitem').map(li => li.textContent)
    const reperes = [/Windows.*R/s, /dxdiag/, /Enregistrer toutes les informations/, /Bureau/, /Ctrl\+A.*Ctrl\+C/s, /Ctrl\+V/]
    expect(etapes).toHaveLength(reperes.length)
    reperes.forEach((repere, i) => expect(etapes[i]).toMatch(repere))

    // la derniere etape cite un bouton de la page : si l'un est renomme sans
    // l'autre, le tutoriel mene a un bouton introuvable
    expect(etapes.at(-1).replaceAll('\u00A0', ' ')).toContain(`« ${boutonLire().textContent} »`)

    // « la zone ci-dessous » doit rester vrai
    expect(tutoriel.compareDocumentPosition(zone()) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy()
  })

  it('remplit les champs, et laisse intact celui que le rapport ne donne pas', async () => {
    const user = userEvent.setup()
    await afficherRempli(user)

    // cochee d'abord : deja decochee, elle ne prouverait pas que l'import agit (#237)
    await user.click(screen.getByLabelText('Carte graphique NVIDIA'))

    fetch.mockResolvedValueOnce(Response.json(MATERIEL))

    await coller(user, 'Machine name: PC-SECRET\nMemory: 32768MB RAM')

    await waitFor(() => expect(champ('ramMb')).toHaveValue('32'))
    expect(champ('cpuMhz')).toHaveValue('3,4')
    expect(champ('cpuCores')).toHaveValue('16')
    expect(champ('storageGb')).toHaveValue('256')
    expect(screen.getByLabelText('Carte graphique NVIDIA')).not.toBeChecked()

    // l'utilisateur sait quoi verifier : le champ absent et les coeurs
    expect(screen.getByRole('status')).toHaveTextContent('Stockage (Go)')
    expect(screen.getByRole('status')).toHaveTextContent('processeurs logiques')

    // RG-04 : le nom du pc n'est pas parti, et le texte colle a disparu
    const [url, options] = fetch.mock.calls[1]
    expect(url).toBe('/api/v1/hardware/parse-dxdiag')
    expect(options.body).toBe('Memory: 32768MB RAM')
    expect(zone()).toHaveValue('')
  })

  // le critere de la us : l'utilisateur garde la main sur les valeurs lues
  it('laisse corriger une valeur remplie', async () => {
    const user = userEvent.setup()
    await afficher()
    fetch.mockResolvedValueOnce(Response.json(MATERIEL))
    await coller(user, 'Memory: 32768MB RAM')
    await waitFor(() => expect(champ('cpuCores')).toHaveValue('16'))

    await user.clear(champ('cpuCores'))
    await user.type(champ('cpuCores'), '8')
    expect(champ('cpuCores')).toHaveValue('8')
  })

  it("refuse un texte quelconque sans appeler l'api", async () => {
    const user = userEvent.setup()
    await afficher()

    await coller(user, 'bonjour')

    expect(screen.getByRole('alert')).toHaveTextContent('ne ressemble pas à un rapport DxDiag')
    expect(fetch).toHaveBeenCalledTimes(1)     // les usages seulement
    // le texte reste en place : on peut le corriger
    expect(zone()).toHaveValue('bonjour')
  })

  it("explique un refus du serveur et n'efface rien", async () => {
    const user = userEvent.setup()
    await afficherRempli(user)
    fetch.mockResolvedValueOnce(Response.json({}, { status: 422 }))

    await coller(user, 'Memory: illisible')

    expect(await screen.findByRole('alert')).toHaveTextContent('ne ressemble pas à un rapport DxDiag')
    expect(champ('ramMb')).toHaveValue('8')
  })

  // #251 : le rapport n'y est pour rien, il doit donc rester dans la zone : on peut
  // reessayer sans refaire tout le tutoriel. les champs deja remplis ne bougent pas
  it.each([
    ['serveur en erreur', () => fetch.mockResolvedValueOnce(Response.json({}, { status: 500 }))],
    ['reseau coupe', () => fetch.mockRejectedValueOnce(new TypeError('Failed to fetch'))],
  ])("dit quoi faire en cas de panne et n'efface rien (%s)", async (_cas, preparerPanne) => {
    const user = userEvent.setup()
    await afficherRempli(user)
    preparerPanne()

    await coller(user, 'Memory: 32768MB RAM')

    expect(await screen.findByRole('alert')).toHaveTextContent("Le rapport n'a pas pu être lu.")
    expect(zone()).toHaveValue('Memory: 32768MB RAM')
    expect(champ('ramMb')).toHaveValue('8')
  })

  // #152 : un bouton desactive perd le focus. au clavier, on ne savait plus ou l'on
  // etait apres la lecture. seul le clavier est joue apres le collage
  it('garde le focus sur le bouton apres la lecture', async () => {
    const user = userEvent.setup()
    await afficher()
    await user.click(boutonDxDiag())
    await user.click(zone())
    await user.paste('Memory: 32768MB RAM')
    fetch.mockResolvedValueOnce(Response.json(MATERIEL))

    await user.tab()
    await user.keyboard('{Enter}')

    await waitFor(() => expect(screen.getByRole('status')).toHaveTextContent('ont été remplis'))
    expect(boutonLire()).toHaveFocus()
  })

  // aria-disabled annonce le bouton comme inactif, mais laisse passer le clic :
  // c'est lire() qui doit ne rien faire
  it('ne fait rien quand la zone est vide', async () => {
    const user = userEvent.setup()
    await afficher()
    await user.click(boutonDxDiag())

    expect(boutonLire()).toHaveAttribute('aria-disabled', 'true')
    await user.click(boutonLire())

    expect(fetch).toHaveBeenCalledTimes(1)     // les usages seulement
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })
})
