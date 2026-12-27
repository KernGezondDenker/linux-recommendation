import { useEffect, useRef, useState } from 'react'
import { flushSync } from 'react-dom'
import ImportDxDiag from './ImportDxDiag.jsx'
import { AIDES_CASES, CHAMPS, erreursDuFormulaire, versApi } from './validation.js'
import VoirFiche from './VoirFiche.jsx'
import AlternativesLogiciels from './AlternativesLogiciels.jsx'
import IconeUsage from './IconeUsage.jsx'
import Aide from './Aide.jsx'
import Bandeau from './Bandeau.jsx'
import BasDePage from './BasDePage.jsx'

// chaine vide par defaut : l'appel devient RELATIF (/api/v1/...) et part
// vers la meme origine que la page, ou nginx le relaie vers l'api. aucune
// adresse de serveur n'est donc inscrite dans le javascript.
//
// ?? et non || : || remplacerait aussi la chaine vide, qui est falsy en
// javascript, et ferait revenir l'adresse en dur. ?? ne se declenche que
// sur null et undefined.
//
// la variable reste lisible pour un cas particulier : viser une api
// distante depuis un poste de dev, sans passer par docker.
const API = import.meta.env.VITE_RECOMMENDATION_URL ?? ''

// les cinq descripteurs sont repris mot pour mot de la grille de codage
// (docs/grille-de-codage.md, §3), qui fait foi. le moteur calcule
// |difficulty_level - niveau_declare| : la soustraction n'aurait aucun
// sens si les deux echelles ne decrivaient pas la meme chose.
// toute modification de l'une doit etre repercutee sur l'autre (CDC §2.5)
const NIVEAUX = [
  "Je n'ai jamais rien installé moi-même",
  'Je sais installer un logiciel (une application) et modifier des réglages',
  "Je suis à l'aise avec mon système, j'ai déjà tapé des commandes dans un terminal",
  'Je configure mon système moi-même',
  'Je sais assembler et administrer un système Linux',
]

// le bouton d'aide des deux cases du materiel (#238) : on y repond par oui ou par
// non, « ou trouver cette valeur » n'aurait pas de sens. \u00A0 = espace insecable
const QUESTION_CASE = 'Comment le savoir\u00A0?'

// le message d'une panne : service en erreur, reseau coupe ou reponse illisible
// (#251). le visiteur ne peut pas la reparer : on lui dit seulement quoi faire
const PANNE =
  "La recommandation n'a pas pu être calculée. " +
  'Vérifiez votre connexion internet, puis réessayez dans une minute.'

export default function App() {

  // UN seul objet d'etat pour tout le formulaire. ses cles portent les
  // noms EXACTS attendus par le record Request. les quatre champs
  // numeriques gardent le TEXTE saisi : Number('') vaudrait 0, et un champ
  // vide ne pourrait plus etre signale. ils redeviennent des nombres dans
  // envoyer(), au moment de construire corps
  const [form, setForm] = useState({
    // rien n'est rempli au depart : une valeur oubliee donnerait un conseil
    // calcule pour un autre ordinateur (#237)
    ramMb: '',
    storageGb: '',
    cpuMhz: '',
    cpuCores: '',
    is32bitOnly: false,
    hasProprietaryGpu: false,
    // '' = pas encore choisi, puis un nombre de 1 a 5
    skillLevel: '',
    selectedUseCases: [],
    // #176 : une INTENTION de l'utilisateur, pas un fait sur sa machine.
    // decochee par defaut : sans elle, le classement est celui d'avant
    // (le serveur traite aussi un champ absent comme false, #175)
    prefersLightweight: false,
  })

  const [resultats, setResultats] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [chargement, setChargement] = useState(false)

  // le titre « Résultats » : il s'affiche sous le bouton d'envoi (#240), donc
  // souvent sous l'ecran. on garde l'element sous la main pour y amener
  // l'utilisateur (#231). une ref et non un etat : la remplir ne doit pas
  // provoquer un nouvel affichage
  const titreResultats = useRef(null)

  // le message d'erreur du serveur : il s'affiche sous le bouton, donc sous
  // l'ecran quand le bouton est tout en bas (#231)
  const messageErreur = useRef(null)

  // les champs que l'utilisateur a deja quittes une fois : { ramMb: true, ... }.
  // un message n'apparait qu'apres, pour ne pas gronder pendant la frappe
  const [touches, setTouches] = useState({})

  // les usages viennent de l'api : un cas d'usage ajoute en base
  // apparait sans toucher au front (§2.4, §4.3)
  const [usages, setUsages] = useState([])
  const [erreurUsages, setErreurUsages] = useState(null)
  // troisieme etat : sans lui, "liste vide" et "pas encore chargee" se
  // confondent, et le message clignoterait au chargement
  const [usagesCharges, setUsagesCharges] = useState(false)
  // au montage du composant, une seule fois : le tableau de dependances
  // vide dit a react de ne jamais rejouer cet effet
  useEffect(() => {
    // si le composant disparait avant la reponse, on n'ecrit plus dans
    // son etat - react avertirait sinon
    let annule = false

    fetch(`${API}/api/v1/use-cases`)
      .then(r => {
        if (!r.ok) throw new Error(`Le catalogue a repondu ${r.status}.`)
        return r.json()
      })
      .then(liste => { if (!annule) { setUsages(liste); setUsagesCharges(true) } })
      .catch(err => {
        // sans cette trace, l'erreur reelle est perdue : le message
        // affiche ne dit pas SI c'est un 404, un 500 ou le reseau
        console.error("chargement des cas d'usage", err)
        if (!annule) {
          setUsagesCharges(true)
          setErreurUsages(
            "Les usages n'ont pas pu être chargés. Rechargez la page\u00A0: " +
            "sans eux, la recommandation serait calculée sans ce critère.")
        }
      })

    return () => { annule = true }
  }, [])

  // les resultats s'affichent sous le bouton (#240) : sans ce focus, rien ne
  // semble se passer apres le clic, et un lecteur d'ecran n'annonce pas le titre
  // (#231). focus() seul ne suffit pas : il ne defile pas si le titre est deja
  // visible en bas de l'ecran, et la premiere carte resterait coupee.
  // preventScroll evite un double defilement : scrollIntoView s'en charge.
  // un effet et non un appel dans envoyer() : le titre n'existe qu'une fois les
  // resultats affiches. le tableau evite de reprendre le focus a chaque frappe
  useEffect(() => {
    if (!resultats) return
    titreResultats.current.focus({ preventScroll: true })
    titreResultats.current.scrollIntoView({ block: 'start' })
  }, [resultats])

  // meme raison que pour les resultats : une erreur hors de l'ecran laisse croire
  // que rien ne s'est passe. deux erreurs identiques de suite sont bien vues, car
  // envoyer() remet erreur a null entre les deux
  useEffect(() => {
    if (erreur) messageErreur.current.focus()
  }, [erreur])

  // on ne modifie JAMAIS l'objet existant : on en construit un nouveau.
  // react compare les references pour savoir s'il doit reafficher, donc
  // une modification sur place passerait inapercue
  const majChamp = (nom, valeur) => setForm(p => ({ ...p, [nom]: valeur }))

  // les valeurs lues dans un rapport DxDiag (#82) remplacent celles des memes
  // champs. les champs absents du rapport ne bougent pas
  const remplirMateriel = valeurs => setForm(p => ({ ...p, ...valeurs }))

  // l'utilisateur quitte un champ : son message d'erreur peut maintenant s'afficher
  const quitter = (nom, e) => {
    // vers le bouton d'envoi : on ne marque rien, la soumission s'en charge.
    // sinon le message decalerait le bouton pendant le clic, et le clic serait perdu
    if (e.relatedTarget?.type === 'submit') return
    setTouches(t => ({ ...t, [nom]: true }))
  }

  const basculerUsage = code => setForm(p => ({
    ...p,
    selectedUseCases: p.selectedUseCases.includes(code)
      ? p.selectedUseCases.filter(c => c !== code)   // deja coche -> on retire
      : [...p.selectedUseCases, code],               // sinon -> on ajoute
  }))

  async function envoyer(e) {
    e.preventDefault()          // sinon le navigateur recharge la page

    // garde le formulaire sous la main : apres un await, React aura vide e.currentTarget
    const formulaire = e.currentTarget

    // la premiere cle est le premier champ a completer, dans l'ordre de l'ecran
    // (voir erreursDuFormulaire). undefined si tout est valide
    const [premier] = Object.keys(erreurs)

    if (premier) {
      // tous les champs passent en « touches » : chaque message s'affiche, meme
      // pour un champ jamais visite. flushSync met le DOM a jour AVANT le focus,
      // pour que le lecteur d'ecran lise le message relie au champ
      flushSync(() => setTouches(Object.fromEntries(Object.keys(form).map(nom => [nom, true]))))
      // emmene l'utilisateur au premier probleme, plutot que de le laisser chercher.
      // querySelector et non elements[premier] : les usages partagent le meme name,
      // et elements rendrait alors une liste, qui n'a pas de focus() (#237)
      formulaire.querySelector(`[name="${premier}"]`).focus()
      return                    // rien n'est envoye
    }

    setChargement(true)
    setErreur(null)
    setResultats(null)

    // le corps envoye au serveur : une COPIE de form ou les quatre champs
    // numeriques redeviennent des nombres. form garde le texte saisi, pour
    // que l'affichage et la validation voient exactement ce qui est tape
    const corps = {
      ...form,
      // versApi et non Number : la saisie est en Go et en GHz, l'API attend
      // des Mo et des MHz (#236)
      ...Object.fromEntries(CHAMPS.map(c => [c.nom, versApi(c, form[c.nom])])),
    }

    try {
      const r = await fetch(`${API}/api/v1/recommendations`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(corps),
      })

      // 400 : une valeur refusee, que le visiteur peut corriger. return et non
      // throw : le catch est reserve aux pannes. finally s'execute quand meme
      if (r.status === 400) {
        setErreur('Une valeur saisie est hors bornes.')
        return
      }
      // ce texte ne va que dans la console, jamais a l'ecran
      if (!r.ok) throw new Error(`Le service a repondu ${r.status}.`)

      // la reponse est un objet { fallbackApplied, results }. results compte
      // 1 a 3 entrees, jamais vide : la regle RG-01 le garantit cote serveur
      setResultats(await r.json())

    } catch (err) {
      // on arrive aussi ici si le reseau tombe ou si CORS bloque. jamais err.message
      // a l'ecran : ce serait un code http ou le texte anglais du navigateur
      console.error('envoi du formulaire', err)
      setErreur(PANNE)
    } finally {
      setChargement(false)
    }
  }

  // les erreurs se DEDUISENT de form : on les recalcule a chaque affichage
  // au lieu de les ranger dans un useState, qui pourrait se desynchroniser
  const erreurs = erreursDuFormulaire(form)

  // les messages des deux questions du profil (#237). ceux du materiel sont lus
  // dans la boucle sur CHAMPS
  const messageNiveau = touches.skillLevel ? erreurs.skillLevel : undefined
  const messageUsages = touches.selectedUseCases ? erreurs.selectedUseCases : undefined

  return (
    <>
      <Bandeau />

      <main>
        <form onSubmit={envoyer} noValidate>
        <fieldset>
          {/* le numero est ecrit dans le texte, pas ajoute en css : il fait ainsi
              toujours partie du nom lu par un lecteur d'ecran (#239) */}
          <legend>1. Votre profil</legend>

          <label>
            <span>Votre niveau</span>
            <select name="skillLevel" required value={form.skillLevel}
              onChange={e => majChamp('skillLevel', Number(e.target.value))}
              onBlur={e => quitter('skillLevel', e)}
              aria-invalid={messageNiveau ? true : undefined}
              aria-describedby={messageNiveau ? 'erreur-skillLevel' : undefined}>
              {/* affichee tant que rien n'est choisi. disabled : on ne peut pas y
                  revenir, ce n'est pas une reponse (#237) */}
              <option value="" disabled>Choisissez votre niveau</option>
              {NIVEAUX.map((libelle, i) => (
                <option key={i} value={i + 1}>{i + 1} — {libelle}</option>
              ))}
            </select>
          </label>
          {messageNiveau && <p id="erreur-skillLevel" className="erreur-champ">{messageNiveau}</p>}

          {/* sur un telephone, la liste fermee coupe le texte du niveau : on le
              repete en entier dessous. index.css ne l'affiche que sur un ecran etroit.
              aria-hidden : un lecteur d'ecran lit deja l'option entiere, il
              l'annoncerait deux fois */}
          {form.skillLevel !== '' && (
            <p className="aide niveau-choisi" aria-hidden="true">
              Votre choix&nbsp;: {NIVEAUX[form.skillLevel - 1]}
            </p>
          )}

          {/* role="group" relie l'intitule a ses cases : sans lui, un lecteur d'ecran
              dit « Jeux video, case a cocher » sans dire a quelle question elle
              repond (NF-04, #152) */}
          <div className="cases" role="group" aria-labelledby="titre-usages"
            aria-describedby={messageUsages ? 'erreur-selectedUseCases' : undefined}>
            <span id="titre-usages">Vos usages (au moins un)</span>

            {/* au-dessus des tuiles : le focus va a la premiere, le message reste
                donc visible juste au-dessus, meme sur un telephone (#237) */}
            {messageUsages && <p id="erreur-selectedUseCases" className="erreur-champ">{messageUsages}</p>}

            {erreurUsages && (
              <p role="alert" className="avertissement">{erreurUsages}</p>
            )}

            {usagesCharges && !erreurUsages && usages.length === 0 && (
              <p role="alert" className="avertissement">
                Aucun cas d'usage n'est disponible pour le moment.
              </p>
            )}{/* le CODE vient de use_case.code en base et ne change jamais ;
                le LIBELLE est affiche et peut etre reformule sans rien
                casser - c'est tout l'interet d'avoir separe les deux
                colonnes (§6.2) */}
            {/* des tuiles, mais toujours de vraies cases dans un label : le clavier,
                le toucher et les lecteurs d'ecran marchent sans code en plus (#239) */}
            <div className="tuiles">
              {usages.map(u => (
                <label key={u.code} className="tuile">
                  <input type="checkbox"
                    name="selectedUseCases"
                    checked={form.selectedUseCases.includes(u.code)}
                    onChange={() => basculerUsage(u.code)} />
                  <IconeUsage code={u.code} />
                  <span>{u.label}</span>
                </label>
              ))}
            </div>
          </div>

          {/* #176 : rangee dans « Votre profil » et non dans « Votre materiel » :
              c'est un souhait, valable quelle que soit la machine. l'input est
              DANS le label : l'etiquette lui est associee sans id, un clic sur
              le texte coche la case, et la barre d'espace la bascule au
              clavier (NF-04), comme les autres cases du formulaire.
              son propre intitule, sinon elle passe pour un sixieme usage. il dit
              ce que la case apporte : « votre souhait » n'a pas ete compris (#227) */}
          <div className="cases" role="group" aria-labelledby="titre-rapidite">
            <span id="titre-rapidite">Priorité à la rapidité (facultatif)</span>
            <label>
              <input type="checkbox" checked={form.prefersLightweight}
                onChange={e => majChamp('prefersLightweight', e.target.checked)} />
              <span>Je veux un système léger et réactif, quelle que soit ma machine</span>
            </label>
          </div>
        </fieldset>


        <fieldset>
          <legend>2. Votre matériel</legend>

          <ImportDxDiag api={API} onValeurs={remplirMateriel} />

          {CHAMPS.map(c => {
            // le message de CE champ, seulement s'il a deja ete quitte.
            // erreurs[c.nom] vaut deja undefined quand le champ est valide
            const message = touches[c.nom] ? erreurs[c.nom] : undefined
            // relient le champ a son aide et a son message, via aria-describedby
            const idAide = `aide-${c.nom}`
            const idErreur = `erreur-${c.nom}`
            return (
              <div key={c.nom} className="champ">
                <label>
                  <span>{c.libelle}</span>
                  {/* text et non number : chrome y supprimait la virgule, « 15,8 »
                      devenait 158 (#236). inputMode garde le clavier a chiffres du
                      telephone. les bornes sont verifiees par messageErreur */}
                  <input type="text" name={c.nom} required
                    placeholder={`Ex. : ${c.exemple}`}
                    inputMode={c.facteur === 1 ? 'numeric' : 'decimal'}
                    value={form[c.nom]}
                    onChange={e => majChamp(c.nom, e.target.value)}
                    onBlur={e => quitter(c.nom, e)}
                    aria-invalid={message ? true : undefined}
                    aria-describedby={message ? `${idAide} ${idErreur}` : idAide} />
                </label>
                {/* fermee au depart, un bouton l'ouvre (#238). HORS du label, sinon le
                    lecteur d'ecran la lirait deux fois, comme nom puis comme description */}
                <Aide id={idAide} sujet={c.libelle} texte={c.aide} />
                {message && <p id={idErreur} className="erreur-champ">{message}</p>}
              </div>
            )
          })}


          <div className="cases">
            <label>

              <input type="checkbox" aria-describedby="aide-hasProprietaryGpu" checked={form.hasProprietaryGpu}
                onChange={e => majChamp('hasProprietaryGpu', e.target.checked)} />
              <span>Carte graphique NVIDIA</span>
            </label>
            <Aide id="aide-hasProprietaryGpu" question={QUESTION_CASE}
              sujet="Carte graphique NVIDIA" texte={AIDES_CASES.hasProprietaryGpu} />
            <label>
              <input type="checkbox" aria-describedby="aide-is32bitOnly" checked={form.is32bitOnly}
                onChange={e => majChamp('is32bitOnly', e.target.checked)} />
              <span>Processeur 32 bits uniquement</span>
            </label>
            <Aide id="aide-is32bitOnly" question={QUESTION_CASE}
              sujet="Processeur 32 bits uniquement" texte={AIDES_CASES.is32bitOnly} />
          </div>
        </fieldset>



        {/* RG-05 : le visiteur sait ce qui est garde avant d'envoyer (#131) */}
        <p className="aide">
          Vos réponses et la première distribution proposée sont enregistrées
          pour des statistiques, sans rien qui vous identifie.
        </p>

        <button type="submit" disabled={chargement || usages.length === 0}>
          {chargement ? 'Calcul en cours…' : 'Obtenir une recommandation'}
        </button>
      </form>

      {erreur && <p ref={messageErreur} tabIndex={-1} className="erreur" role="alert">{erreur}</p>}

      {/* #240 : apres le formulaire, pour que la reponse suive les questions et que
          le formulaire ne bouge pas quand elle arrive. l'ordre du jsx est aussi
          celui de la touche Tab et des lecteurs d'ecran */}
      {resultats && (
        <section aria-live="polite">
          {/* tabIndex : sans lui, un titre ne peut pas recevoir le focus. -1 l'autorise
              depuis le code, sans ajouter un arret a la touche Tab */}
          <h2 ref={titreResultats} tabIndex={-1}>Résultats</h2>
          {/* RG-01 : avec le repli, rien ne prouve qu'une distribution convienne. ne pas
              ecrire « aucune ne satisfait » : Manjaro et Gentoo passent les filtres
              parce qu'elles ne publient aucun minimum (#241) */}
          {resultats.fallbackApplied && (
            <p role="alert" className="avertissement">
              Nous ne pouvons pas garantir qu'une distribution du catalogue convient à votre machine.
              Voici, à titre indicatif, celles qui demandent le moins de mémoire, ou dont l'éditeur ne publie pas de minimum. 
            </p>
          )}
          {/* i est la position dans la liste, que le moteur a deja triee : le front
              affiche le classement, il ne le recalcule jamais */}
          {resultats.results.map((d, i) => {
            // avec le repli RG-01, rien ne prouve que la premiere convienne : la
            // recommander contredirait l'avertissement affiche juste au-dessus
            const premiere = i === 0 && !resultats.fallbackApplied
            return (
              <article key={d.distributionId} className={premiere ? 'premiere' : undefined}>
                {/* le rang est ecrit, pas seulement montre par la couleur ou la taille
                    (NF-04). hors du h3, qui reste le nom seul de la distribution */}
                <p className="rang">{premiere ? 'N° 1, notre recommandation' : `N° ${i + 1}`}</p>
                <header>
                  <h3>{d.name}</h3>
                  {/* l'echelle est ecrite : « 76 » seul ne dit rien a un debutant. le
                      moteur ramene deja le score entre 0 et 100 (cahier §2.3) */}
                  <span className="score">{d.score}<span className="echelle"> / 100</span></span>
                </header>
                {/* RG-03 : on affiche les motifs produits par le moteur,
                    jamais un texte redige ici. c'est ce qui garantit que
                    l'explication montree est bien celle du calcul */}
                <ul>
                  {d.reasons.map((motif, m) => <li key={m}>{motif}</li>)}
                </ul>
                <VoirFiche api={API} id={d.distributionId} nom={d.name} />
              </article>
            )
          })}
        </section>
      )}

        <AlternativesLogiciels api={API} />

      </main>
      <BasDePage />
    </>
  )
}
