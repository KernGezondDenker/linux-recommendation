// le bandeau du haut de page, affiche seul : aucun serveur a simuler, il ne
// charge rien
import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import Bandeau from './Bandeau.jsx'

describe('bandeau', () => {
  // on cherche le role et non la balise : c'est ce qu'un lecteur d'ecran annonce
  it('est le repere banniere de la page', () => {
    render(<Bandeau />)
    expect(screen.getByRole('banner')).toBeInTheDocument()
  })

  // level : le titre de la page, pas un titre de section. le debut du texte
  // suffit : une reformulation de la fin ne doit pas casser le test
  it('contient le titre de la page', () => {
    render(<Bandeau />)
    expect(screen.getByRole('heading', { level: 1 })).toHaveTextContent('Quelle distribution Linux')
  })

  // le dessin est cache aux lecteurs d'ecran, donc a getByRole aussi : on le
  // cherche directement dans le html, comme les icones des usages (#239)
  it("cache le dessin aux lecteurs d'ecran", () => {
    const { container } = render(<Bandeau />)
    expect(container.querySelector('svg')).toHaveAttribute('aria-hidden', "true")
  })
})