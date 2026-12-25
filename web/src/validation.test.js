// les tests de validation.js : des fonctions pures, donc ni navigateur ni react.
// si une borne ou un message change sans que ce soit voulu, le test rougit
// avant que l'utilisateur ne le voie (tache 77)
import { describe, expect, it } from 'vitest'
import { CHAMPS, erreursDuFormulaire, messageErreur, versApi } from './validation.js'

// on part de CHAMPS au lieu de recopier les bornes : le test verifie la vraie
// configuration du formulaire. la recherche se fait par 'nom', la cle envoyee au
// serveur, et non par 'libelle', un texte qui peut etre reformule
const RAM = CHAMPS.find(c => c.nom === 'ramMb')

describe('messageErreur', () => {
  // le cas a l'origine de la tache 76 : Number('') vaut 0, un champ vide
  // etait donc pris pour un zero au lieu d'etre signale comme manquant
  it('signale un champ vide comme obligatoire', () => {
    expect(messageErreur(RAM, '')).toBe('Ce champ est obligatoire.')
  })

  // l'inverse compte autant : une fonction qui refuserait tout passerait le
  // test precedent, mais bloquerait l'envoi de toutes les machines
  it('accepte une valeur entre les bornes', () => {
    expect(messageErreur(RAM, '8192')).toBeNull()
  })

  // 512.5 est ENTRE les bornes : seul le controle du nombre entier peut le
  // refuser. avec 2.5, le test des bornes l'aurait arrete aussi
  it('refuse un nombre decimal', () => {
    expect(messageErreur(RAM, '512.5')).toBe('Saisissez un nombre entier, sans virgule.')
  })

  // bornes INCLUSES, comme @Min/@Max cote serveur. les valeurs sont ecrites en
  // dur, et non lues dans CHAMPS : une borne modifiee par erreur doit rougir ici
  it.each(['128', '1048576'])('accepte la borne %s', brut => {
    expect(messageErreur(RAM, brut)).toBeNull()
  })

  // les voisins des bornes : avec le test precedent, ils prouvent que la limite
  // est exactement au bon endroit, et pas une valeur plus loin.
  // on ne compare que le debut du message : toLocaleString separe les milliers
  // par une espace fine insecable, impossible a distinguer a l'oeil d'une espace
  it.each(['127', '1048577'])('refuse %s, juste hors des bornes', brut => {
    expect(messageErreur(RAM, brut)).toMatch(/entre 128 et/)
  })
})

// une saisie valide, dont chaque test ne change que ce qu'il etudie
const VALIDE = { ramMb: '8192', storageGb: '256', cpuMhz: '2400', cpuCores: '4' }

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
