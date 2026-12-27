// les tests de validation.js : des fonctions pures, donc ni navigateur ni react.
// si une borne ou un message change sans que ce soit voulu, le test rougit
// avant que l'utilisateur ne le voie (tache 77)
import { describe, expect, it } from 'vitest'
import { CHAMPS, erreursDuFormulaire, messageErreur, versApi, versSaisie } from './validation.js'

// on part de CHAMPS au lieu de recopier les bornes : le test verifie la vraie
// configuration du formulaire. la recherche se fait par 'nom', la cle envoyee au
// serveur, et non par 'libelle', un texte qui peut etre reformule
const RAM = CHAMPS.find(c => c.nom === 'ramMb')
const FREQUENCE = CHAMPS.find(c => c.nom === 'cpuMhz')
const COEURS = CHAMPS.find(c => c.nom === 'cpuCores')

describe('messageErreur', () => {
  // le cas a l'origine de la tache 76 : Number('') vaut 0, un champ vide
  // etait donc pris pour un zero au lieu d'etre signale comme manquant.
  // des espaces seuls valent 0 aussi (#236)
  it.each(['', '  '])('signale un champ vide comme obligatoire (« %s »)', brut => {
    expect(messageErreur(RAM, brut)).toBe('Ce champ est obligatoire.')
  })

  // l'unite est affichee par Windows a cote du nombre : on la recopie facilement
  it.each(['16 Go', 'seize'])('refuse le texte « %s »', brut => {
    expect(messageErreur(RAM, brut)).toBe('Saisissez seulement un nombre, sans espace ni unité.')
  })

  // l'inverse compte autant : une fonction qui refuserait tout passerait les
  // tests precedents, mais bloquerait l'envoi de toutes les machines
  it('accepte une valeur entre les bornes', () => {
    expect(messageErreur(RAM, '8')).toBeNull()
  })

  // 2.5 est ENTRE les bornes : seul le controle du nombre entier peut le
  // refuser. sur les coeurs, car la memoire accepte les decimales (#236)
  it('refuse un nombre decimal', () => {
    expect(messageErreur(COEURS, '2.5')).toBe('Saisissez un nombre entier, sans virgule.')
  })

  // bornes INCLUSES, comme @Min/@Max cote serveur. les valeurs sont ecrites en
  // dur, et non lues dans CHAMPS : une borne modifiee par erreur doit rougir ici.
  // en Go, comme la saisie : 0,125 Go = 128 Mo (#236)
  it.each(['0,125', '1024'])('accepte la borne %s', brut => {
    expect(messageErreur(RAM, brut)).toBeNull()
  })

  // les voisins des bornes : avec le test precedent, ils prouvent que la limite
  // est exactement au bon endroit, et pas une valeur plus loin.
  // on ne compare que le debut du message : toLocaleString separe les milliers
  // par une espace fine insecable, impossible a distinguer a l'oeil d'une espace
  it.each(['0,124', '1024,001'])('refuse %s, juste hors des bornes', brut => {
    expect(messageErreur(RAM, brut)).toMatch(/entre 0,125 et/)
  })

  // trop pres de la borne pour survivre a l'arrondi de versApi : 0,1249 Go
  // donne 128 Mo et 1024,0001 Go donne 1048576 Mo, deux valeurs valides (#247)
  it.each(['0,1249', '1024,0001'])('refuse %s, que l\'arrondi ramenerait sur la borne', brut => {
    expect(messageErreur(RAM, brut)).toMatch(/entre 0,125 et/)
  })

  // 0,21 : la virgule mal placee de 2,1. il ecartait des distributions a tort (#247)
  it.each(['0,0005', '0,21', '0,4999', '100,0001'])('refuse une frequence de %s GHz', brut => {
    expect(messageErreur(FREQUENCE, brut)).toBe('Saisissez une valeur entre 0,5 et 100.')
  })

  // 0,8 : une vitesse de base sous 1 GHz existe, elle ne doit pas bloquer
  it.each(['0,5', '0,8', '100'])('accepte une frequence de %s GHz', brut => {
    expect(messageErreur(FREQUENCE, brut)).toBeNull()
  })
})

// une saisie valide, dont chaque test ne change que ce qu'il etudie
const VALIDE = {
  skillLevel: 2, selectedUseCases: ['OFFICE'],
  ramMb: '8', storageGb: '256', cpuMhz: '2,4', cpuCores: '4',
}

describe('erreursDuFormulaire', () => {
  // envoyer() se fie a cet objet pour laisser partir la requete
  it('renvoie un objet vide quand tout est valide', () => {
    expect(erreursDuFormulaire(VALIDE)).toEqual({})
  })

  // deux erreurs et non une : une fonction qui s'arreterait a la premiere
  // passerait un test a une seule erreur
  it('ne cite que les champs en erreur', () => {
    const erreurs = erreursDuFormulaire({ ...VALIDE, cpuMhz: '', cpuCores: '0' })
    expect(Object.keys(erreurs)).toEqual(['cpuMhz', 'cpuCores'])
  })

  // le formulaire a l'ouverture (#237). toEqual sur un tableau verifie aussi
  // l'ORDRE : envoyer() place le focus sur la premiere cle
  it("cite tout ce qui manque, dans l'ordre de l'ecran", () => {
    const vide = {
      skillLevel: '', selectedUseCases: [],
      ramMb: '', storageGb: '', cpuMhz: '', cpuCores: '',
    }
    expect(Object.keys(erreursDuFormulaire(vide))).toEqual(
      ['skillLevel', 'selectedUseCases', 'ramMb', 'storageGb', 'cpuMhz', 'cpuCores'])
  })

  // une ligne par question du profil : la valeur vide et son message
  it.each([
    ['skillLevel', '', 'Choisissez votre niveau.'],
    ['selectedUseCases', [], 'Cochez au moins un usage.'],
  ])('reclame %s quand il manque', (nom, valeur, message) => {
    expect(erreursDuFormulaire({ ...VALIDE, [nom]: valeur })).toEqual({ [nom]: message })
  })
})

// un exemple refuse par le formulaire induirait en erreur (#237)
it.each(CHAMPS)('donne un exemple valide pour $nom', champ => {
  expect(messageErreur(champ, champ.exemple)).toBeNull()
})

// un pc de 8 Go affiche 7,8 : sans la consigne, il perd Bazzite, qui en
// demande 8 (#247)
it("demande d'arrondir la memoire au nombre entier superieur", () => {
  expect(RAM.aide).toContain('Arrondissez au nombre entier supérieur.')
  expect(RAM.aide).toContain('15,8 Go = 16.')
})

describe('versApi', () => {
  // la virgule, le point et l'arrondi, sur les vrais facteurs de CHAMPS
  it.each([
    ['ramMb', '16', 16384],
    ['ramMb', '15,8', 16179],
    ['ramMb', '15.8', 16179],
    ['cpuMhz', '2,1', 2100],
    ['cpuMhz', '2,03', 2030],
    ['cpuCores', '2.5', 2.5]
  ])('%s : « %s » donne %s', (nom, brut, attendu) => {
    const champ = CHAMPS.find(c => c.nom === nom)
    expect(versApi(champ, brut)).toBe(attendu)
  })
})

describe('versSaisie', () => {
  it.each([
    ['ramMb', 32768, '32'],
    ['ramMb', 16179, '15,8'],
    ['cpuMhz', 3400, '3,4'],
    ['cpuMhz', 2030, '2,03'],
    ['storageGb', 475, '475']
  ])('%s : %s donne « %s »', (nom, valeur, attendu) => {
    const champ = CHAMPS.find(c => c.nom === nom)
    expect(versSaisie(champ, valeur)).toBe(attendu)
  })
})
