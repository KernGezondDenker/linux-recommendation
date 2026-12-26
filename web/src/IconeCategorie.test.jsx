// les icones des categories de logiciels (#245), testees comme celles des usages :
// cachees aux lecteurs d'ecran, on les cherche directement dans le html
import { render } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import IconeCategorie from './IconeCategorie.jsx'

describe('icone des categories', () => {
  // les sept categories qui ont au moins un logiciel de remplacement au catalogue.
  // une faute dans une cle, meme un accent oublie, ferait disparaitre l'icone
  it.each(['Bureautique', 'Graphisme', 'Vidéo', 'Audio', 'Développement', 'Conception', 'Jeux'])('dessine une icone decorative pour %s', categorie => {
    const { container } = render(<IconeCategorie categorie={categorie} />)
    expect(container.querySelector('svg')).toHaveAttribute('aria-hidden', 'true')
  })

  // le catalogue peut recevoir une categorie sans que le front change (cahier §2.4)
  it('ne dessine rien pour une categorie inconnue', () => {
    const { container } = render(<IconeCategorie categorie="Nouvelle categorie" />)
    expect(container).toBeEmptyDOMElement()
  })
})
