// les tests d'une aide depliable (#238), seule avec un champ : le formulaire
// complet a ses propres tests dans App.test.jsx
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import Aide from './Aide.jsx'

const TEXTE = 'Lisez la ligne Cœurs.'

const champ = () => screen.getByLabelText('Cœurs')
const aide = () => screen.getByText(TEXTE)
// le nom contient aussi le sujet : six boutons au meme nom seraient
// impossibles a distinguer pour un lecteur d'ecran
const bouton = () => screen.getByRole('button', { name: /^Où trouver cette valeur.*Nombre de cœurs$/ })

// un vrai form autour : c'est lui qui revele un bouton sans type="button".
// rend la fausse fonction d'envoi, pour verifier qu'elle n'est jamais appelee
function afficher() {
  const envoi = vi.fn(e => e.preventDefault())
  render(
    <form onSubmit={envoi}>
      <input aria-label="Cœurs" aria-describedby="aide-test" />
      <Aide id="aide-test" sujet="Nombre de cœurs" texte={TEXTE} />
    </form>
  )
  return envoi
}

describe('Aide', () => {
  it("est fermee au depart, puis s'ouvre et se referme au clic", async () => {
    const user = userEvent.setup()
    afficher()
    expect(aide()).not.toBeVisible()
    expect(bouton()).toHaveAttribute('aria-expanded', 'false')

    await user.click(bouton())
    expect(aide()).toBeVisible()
    expect(bouton()).toHaveAttribute('aria-expanded', 'true')

    await user.click(bouton())
    expect(aide()).not.toBeVisible()
  })

  // les deux touches qui activent un bouton (NF-04)
  it.each([['Entree', '{Enter}'], ['Espace', ' ']])("s'ouvre avec la touche %s sans envoyer le formulaire", async (_nom, touche) => {
    const user = userEvent.setup()
    const envoi = afficher()

    bouton().focus()
    await user.keyboard(touche)

    expect(aide()).toBeVisible()
    expect(envoi).not.toHaveBeenCalled()
  })

  // le critere de la tache : fermee, l'aide reste lue avec son champ
  it('decrit le champ meme fermee', () => {
    afficher()
    expect(aide()).not.toBeVisible()
    expect(champ()).toHaveAccessibleDescription(TEXTE)
  })

  // sinon le champ quitte affiche son message, et le bouton bouge sous la souris
  it('laisse le focus dans le champ pendant un clic', async () => {
    const user = userEvent.setup()
    afficher()

    await user.click(champ())
    await user.click(bouton())

    expect(champ()).toHaveFocus()
  })
})
