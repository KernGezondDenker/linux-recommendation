// l'import DxDiag sans navigateur : le tri des lignes et la traduction de la
// reponse (#82). le rapport ci-dessous est invente, il ne vient d'aucun pc
import { describe, expect, it } from 'vitest'
import { reduireRapport, versFormulaire } from './dxdiag.js'
import { erreursDuFormulaire } from './validation.js'

const RAPPORT = [
  '------------------',
  'System Information',
  '             Machine name: PC-SECRET',
  '         Operating System: Windows 11 Home 64-bit (10.0, Build 26100)',
  '                Processor: Exemple (8 CPUs), ~2.0GHz',
  '                   Memory: 8192MB RAM',
  '      Available OS Memory: 8000MB RAM',
  '           Card name: NVIDIA Exemple',
  '      Display Memory: 4096 MB',
  '      Drive: C:',
  ' Free Space: 66.6 GB',
  'Total Space: 475.7 GB',
].join('\r\n')

describe('reduireRapport', () => {
  it('garde les six lignes utiles, dans leur ordre', () => {
    expect(reduireRapport(RAPPORT).split('\n').map(l => l.split(':')[0].trim())).toEqual(
      ['Operating System', 'Processor', 'Memory', 'Card name', 'Drive', 'Total Space'])
  })

  // RG-05 : le nom du pc ne doit pas quitter le navigateur
  it('retire le nom du pc', () => {
    expect(reduireRapport(RAPPORT)).not.toContain('PC-SECRET')
  })

  // le cas qui justifie la fonction : un vrai rapport depasse la limite du serveur
  it('ramene un rapport de plus de 64 Ko sous la limite', () => {
    const long = RAPPORT + '\r\n     Name: Exemple de pilote'.repeat(5000)
    expect(long.length).toBeGreaterThan(64 * 1024)
    expect(reduireRapport(long)).toBe(reduireRapport(RAPPORT))
  })

  // un copier-coller peut remplacer les espaces par des insecables (#247).
  // toBe : l'etiquette ET la valeur doivent repartir avec des espaces simples,
  // car le serveur ne lit pas « Memory: 8192MB » apres une espace insecable
  it.each([
    ['insecables', '\u00A0'],
    ['fines insecables', '\u202F'],
  ])('lit un rapport aux espaces %s', (_, espace) => {
    expect(reduireRapport(RAPPORT.replaceAll(' ', espace))).toBe(reduireRapport(RAPPORT))
  })

  it.each(['', 'bonjour', ': rien', 'Machine name: PC'])('renvoie un texte vide pour « %s »', texte => {
    expect(reduireRapport(texte)).toBe('')
  })
})

const COMPLET = {
  ramMb: 8192, storageGb: 475, cpuMhz: 2000, cpuCores: 8, cpuCoresAreLogical: true,
  is32bitOnly: false, hasProprietaryGpu: true,
}

describe('versFormulaire', () => {
  // le formulaire garde du texte : un nombre y casserait la validation
  it('donne du texte pour les nombres et garde les booleens', () => {
    expect(versFormulaire(COMPLET)).toEqual({
      valeurs: {
        ramMb: '8', storageGb: '475', cpuMhz: '2', cpuCores: '8',
        is32bitOnly: false, hasProprietaryGpu: true,
      },
      manquants: [],
    })
  })

  // l'import et le formulaire doivent parler la meme unite : 8192 Go serait
  // refuse a l'envoi (#236)
  it('donne des valeurs que le formulaire accepte', () => {
    // le rapport ne dit rien du profil : on le complete, comme le visiteur (#237)
    const profil = { skillLevel: 2, selectedUseCases: ['OFFICE'] }
    expect(erreursDuFormulaire({ ...profil, ...versFormulaire(COMPLET).valeurs })).toEqual({})
  })

  // false est une reponse, null une absence de reponse : ne pas les confondre
  it('range les valeurs nulles dans les manquants, pas les false', () => {
    const { valeurs, manquants } = versFormulaire({ ...COMPLET, storageGb: null, is32bitOnly: null, hasProprietaryGpu: false })
    expect(valeurs).not.toHaveProperty('storageGb')
    expect(valeurs.hasProprietaryGpu).toBe(false)
    expect(manquants).toEqual(['Stockage (Go)', 'Processeur 32 bits uniquement'])
  })
})
