// les icones des usages (#239). elles sont cachees aux lecteurs d'ecran, donc a
// getByRole aussi : on les cherche directement dans le html
import { render } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import IconeUsage from './IconeUsage.jsx'

describe('icone des usages', () => {
  it.each(['OFFICE', 'GAMING', 'CREATIVE', 'DEVELOPMENT', 'EDUCATION'])('dessine une icone decorative pour %s', code => {
    const { container } = render(<IconeUsage code={code} />)
    expect(container.querySelector('svg')).toHaveAttribute('aria-hidden', 'true')
  })

  // le catalogue peut recevoir un usage sans que le front change (cahier §2.4)
  it('ne dessine rien pour un usage inconnu', () => {
    const { container } = render(<IconeUsage code="NOUVEL_USAGE" />)
    expect(container).toBeEmptyDOMElement()
  })
})
