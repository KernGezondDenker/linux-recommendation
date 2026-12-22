// les tests de validation.js : des fonctions pures, donc ni navigateur ni react.
// si une borne ou un message change sans que ce soit voulu, le test rougit
// avant que l'utilisateur ne le voie (tache 77)
import { describe, expect, it } from 'vitest'
import { CHAMPS, messageErreur } from './validation.js'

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
    expect(messageErreur(RAM, '8192')).toBe(null)
  })
})