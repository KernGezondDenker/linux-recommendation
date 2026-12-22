// lance par vitest avant chaque fichier de test (voir vite.config.js)

// ajoute a expect des verifications lisibles sur la page : toBeInTheDocument,
// toBeEnabled, toHaveFocus...
import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach } from 'vitest'

// retire de la page le formulaire du test precedent. testing library ne le fait
// seule que si afterEach est global, ce qui n'est pas le cas ici. sans cette
// ligne, le deuxieme test trouverait deux formulaires dans la page
afterEach(cleanup)