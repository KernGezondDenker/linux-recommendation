# Cahier des charges — LinuxRecommendation

- **Section** : Bachelier en informatique de gestion
- **Année académique** : 2026-2027
- **Unité d'enseignement** : Projet d'intégration de développement (7534 35 U32 D2)
- **Chargé de cours** : Yolan Fery
- **Auteurs** : Mücahit Gursever et Martin Buchet
- **Dépôt** : `https://github.com/KernGezondDenker/linux-recommendation`

| Version | Objet de la révision |
|---|---|
| 1.0 | Version initiale |
| 2.0 | Repositionnement du périmètre ; correction de la formule de score ; définition des cas d'usage ; ajout de la grille de codage et de l'analyse de sensibilité |
| 2.1 | Critère des pilotes graphiques exprimé en table de correspondance ; précision du caractère binaire du critère de confort matériel |
| 2.2 | Axe `LEARNING` remplacé par `EDUCATION` (test de non-redondance) ; filtre processeur porté sur la fréquence et non sur un score de référence ; exigences non publiées rendues nullables |
| 2.3 | Suppression du catalogue de composants (`cpu`, `gpu`) au profit de la saisie directe des caractéristiques ; mise en conformité du document avec le code livré : filtre processeur, langage d'interface, coefficients du moteur, exemple chiffré ; dette d'implémentation de RG-01 consignée |
| 2.4 | Alignement sur le suivi Taiga : plan d'implémentation en 12 sprints (§10), mise en ligne au sprint 4 (§9.3), user stories suivies comme stories du backlog et issues réservées aux anomalies (§8.1) ; registre d'images en transition GHCR → Docker Hub (§5.1, §9) ; `securite.md` signalé comme à venir (§5.2) |
| 2.5 | Exemple chiffré et analyse de sensibilité (§2.3) recalculés après la migration V5 (exigences matérielles de Fedora et de Linux Mint, difficulté d'Ubuntu Studio) |
| 2.6 | Publication des images enchaînée à release-please, une version par service (§9.1, §9.2, annexe B.6) |
| 2.7 | Publication des images sur Docker Hub, fin de l'état transitoire GHCR (§5.1, §9.1, §9.2) |
| 2.8 | Déploiement continu sur la VM par SSH, après chaque release (§9.1, §9.3, annexe B.6) |
| 2.9 | Règle des motifs précisée : un critère nul reste muet sur une échelle ascendante, mais l'écart de compétence nul produit un motif, son échelle se terminant à zéro (§2.3, US-06) |
| 2.10 | Tests lancés une seule fois par release, avant toute publication d'image (§9.2, annexe B.6) |
| 2.11 | Critère de légèreté (US #170) : bonus de +10 sur demande explicite, étendue du score brut portée de 115 à 125 points, exemple chiffré recalculé avec Xubuntu (§2.3) ; axe `LEGACY_HARDWARE` écarté au profit d'une case à cocher (§2.4) ; colonne `is_lightweight` (§6.2) |
| 2.12 | Analyse de sensibilité étendue à vingt profils et à toutes les notes du catalogue (US #113, NF-06) : synthèse au §2.3, détail dans `docs/mesures/nf-06.md` ; règle de départage précisée (§11) |
| 2.13 | Revue de sécurité (US #145) : parades du §7.2 vérifiées une à une dans `docs/securite.md` ; mots de passe par défaut retirés de `docker-compose.yml` et limites complétées (§7.3) |
| 2.14 | Exemple chiffré et analyse de sensibilité (§2.3) recalculés après la migration V8 (poids de Fedora Workstation en jeu et en création, issus du double codage) |
| 2.15 | Règle de départage des égalités de score par les exigences matérielles minimales (§2.3, phase 3) ; exemple chiffré et analyse de sensibilité recalculés ; piste retirée du §11 |
| 2.16 | Route `parse-dxdiag` disponible (US #78) : contrat (§4.3) et parade de taille (§7.2) |
| 2.17 | Route `sessions` disponible (US #129) : contrat (§4.3), contenu exact d'une session (§6.2) |
| 2.18 | Fiche d'une distribution (US #120) : appels directs de l'interface au catalogue par le relais de nginx, sans CORS dans `catalog-service` (§4.1) |
| 2.19 | Dépendances Maven gardées en cache d'une release à l'autre, pour la construction des images et pour l'analyse des dépendances (§9.2) |
| 2.20 | Chaque recommandation est historisée en arrière-plan (US #129) : tolérance aux pannes (§4.2) et limites (§7.3) |
| 2.21 | Routes `applications` et `alternatives` disponibles (US #124) : contrat (§4.3) |
| 2.22 | Écran des alternatives logicielles (US #124) : routes `applications` relayées par nginx (§4.1) |
| 2.23 | Catalogue de logiciels porté de 10 à 40, chaque cas d'usage couvert (US #124) : données (§6.1), sources au registre (§5.1) |
| 2.24 | Logiciels absents de Linux signalés à l'écran (US #124) ; disponibilité par distribution non affichée, choix expliqué (§6.2) |
| 2.25 | Motif d'usage détaillé (US #225) : une phrase par note de la grille au lieu d'une phrase unique, calcul inchangé (§2.3) |
| 2.26 | Catalogue porté de 6 à 14 distributions (US #181) : liste retenue, distributions écartées et volumétrie (§6.3, §11), données (§2.3, §6.2) |
| 2.27 | Exemple chiffré recalculé sur les 14 distributions (US #181) : classement complet, profils de niveau 5 et 32 bits, limite du repli RG-01 (§2.3) |
| 2.28 | Analyse de sensibilité refaite sur les 14 distributions (US #181, NF-06) : résultats et notes à consolider (§2.3) |
| 2.29 | Avertissement RG-01 rétabli (US #181) : déclencheur et choix des distributions du repli (§2.2, §2.3) |
| 2.30 | Premier audit d'accessibilité (US #149, NF-04) : résultats et défauts à corriger dans `docs/mesures/nf-04.md` |
| 2.31 | Temps de réponse mesuré à nouveau sur les 14 distributions (US #181, NF-01) : résultats dans `docs/mesures/nf-01.md` |
| 2.32 | Défauts d'accessibilité corrigés et second audit (US #149, NF-04) : résultats dans `docs/mesures/nf-04.md` |
| 2.33 | Consigne des essais utilisateurs (US #225) : texte lu aux testeurs, questions et fiche de notes dans `docs/essais/consigne.md` |
| 2.34 | Consultation des sessions par l'administrateur (US-08, US #133) : requêtes SQL documentées plutôt qu'une route, choix et limites (§7.1) |
| 2.35 | Trois notes de CachyOS corrigées par la migration V12 (US #214) : difficulté 4, `GAMING` 4, `EDUCATION` 3 ; exemple chiffré et analyse de sensibilité recalculés (§2.3), catalogue (§6.3) |
| 2.36 | Bandeau illustré et icône d'onglet (US #229) : composant tiers et licence (§5.5) |
| 2.37 | Nom de domaine Duck DNS (§9.3) ; absence de HTTPS précisée (§4.1, §7.3) |
| 2.38 | Bas de page (US #229) : auteurs, avertissement, données enregistrées, marque Linux et liens utiles (§5.5) |
| 2.39 | Débit des requêtes limité par adresse IP dans nginx (US #145, #252) : réglage et limites (§7.3) |
| 2.40 | Bas de page réparti en trois colonnes (US #229, #254) (§5.5) |
| 2.41 | Relecture avant la remise (US #153, #154) : contenu du questionnaire (§1.3), organisation du dépôt (§5.2), release-please (§8.2), tests MongoDB (§9.1), mise en ligne (§9.3), fonctionnalités F2, F6 et F7 (§10) |
| 2.42 | Traçabilité avec la grille d'évaluation (US #153, #155) : critères regroupés par acquis, une preuve réelle pour chacun (§12) |
| 2.43 | Absence de HTTPS justifiée par la consigne de l'enseignant (US #153, #154) (§7.3) |
| 2.44 | Sauvegarde manuelle de la base (§7.3) et contrôle du catalogue après chaque déploiement (§9.3) (US #201, #255) |
| 2.45 | Répartition réelle du travail (§8.3) ; dates des sprints 11 et 12 alignées sur Taiga (§10) (US #153, #154) |
| 2.46 | Contrôle de sécurité refait sur la version 1.0.0 (`docs/securite.md`) ; passage en 1.0.0 demandé par `Release-As` (annexe B.6) ; oral fixé au 7 janvier, donc 11 sprints (§10) (US #154, #256) |
| 2.47 | Relecture après l'audit final (US #153, #154) : en-tête, statut du relevé Excel, temps de réponse (§1.2), architecture (§4.1), Docker Hub (§5.1), rythme des commits (§8.2), mise en ligne (§10), effet du type `docs` (annexe B.5) |
| 2.48 | Résultats des essais utilisateurs (US #225) dans `docs/essais/resultats.md`, captures du site dans le README, nouvelle répétition de la bascule (US #153, #154) |

**Documents associés**

- `docs/note-technique-algorithme-et-base.md` — conception initiale (octobre 2026), conservée à titre historique ; la référence à jour est le présent document (§2.3 et §6)
- `docs/grille-de-codage.md` — critères d'attribution des notes de difficulté et de pertinence
- `docs/registre-des-attributions.md` — notes attribuées à chaque distribution, avec leurs sources
- `docs/mesures/nf-01.md` : temps de réponse du moteur : trois séries de mesures, avec 5 puis 14 distributions
- `docs/mesures/nf-04.md` : audit d'accessibilité : résultats par écran, parcours au clavier et défauts trouvés
- `docs/mesures/nf-06.md` : analyse de sensibilité du classement : profils représentatifs, résultats et cas instables
- `docs/essais/consigne.md` : essais utilisateurs : consigne lue aux testeurs, trois questions et fiche de notes
- `docs/essais/resultats.md` : résultats des essais utilisateurs, blocages corrigés et limites
- `docs/securite.md` : revue de sécurité : surface d'attaque, preuve de chaque parade du §7.2, limites reconnues
- `docs/consulter-les-sessions.md` : consultation des recommandations générées par l'administrateur (US-08) : choix, commandes, lecture et limites
- `docs/releve-des-distributions.xlsx` — relevé des vingt-et-une distributions examinées, dans leur état au 10/12/2026 ; le registre, tenu à jour depuis, fait foi
- `catalog-service/src/main/resources/db/migration/V1__init_schema.sql` — schéma initial ; les tables sont décrites au §6
- `CONTRIBUTING.md` — règles de contribution : branches, commits, pull requests

---

## 1. Présentation du projet

### 1.1 Contexte et problème

Un utilisateur de Windows qui envisage de migrer vers Linux se heurte à un obstacle immédiat : il existe plusieurs centaines de distributions, et les comparatifs disponibles en ligne sont soit trop techniques, soit réduits à des classements de popularité sans rapport avec la situation réelle du demandeur.

Deux facteurs déterminent pourtant la réussite d'une migration, et aucun n'est correctement traité par ces comparatifs :

- **Le matériel** — une machine ancienne ne supportera pas un environnement de bureau moderne ; une carte graphique NVIDIA impose une distribution qui fournit les pilotes propriétaires, sous peine d'une configuration manuelle rebutante.
- **Le profil de l'utilisateur** — son niveau de compétence, son usage quotidien et les logiciels dont il dépend.

### 1.2 Objectif

Développer une application web qui **filtre un catalogue documenté de distributions Linux** selon la configuration matérielle et le profil de l'utilisateur, classe les résultats selon des pondérations publiées, et **justifie chaque classement**. L'application signale par ailleurs les logiciels Windows sans équivalent natif sous Linux et propose des alternatives.

La formulation est délibérément mesurée. L'application ne prétend pas « savoir mieux » que l'utilisateur : elle applique des critères vérifiables à des données sourcées, et rend ce raisonnement inspectable.

### 1.3 Périmètre fonctionnel

**Inclus :**

| # | Fonctionnalité |
|---|---|
| F1 | Saisie manuelle des caractéristiques matérielles (mémoire, stockage, fréquence et nombre de cœurs du processeur, architecture, présence d'une carte graphique à pilote propriétaire) |
| F2 | Import de la configuration par copier-coller d'un rapport DxDiag, avec tutoriel d'accès |
| F3 | Questionnaire de profilage (niveau de compétence, usages, souhait d'un système léger) |
| F4 | Moteur de recommandation retournant un classement motivé |
| F5 | Fiche descriptive de chaque distribution recommandée |
| F6 | Répertoire des logiciels Windows et de leurs alternatives Linux |
| F7 | Historisation anonyme des recommandations générées |

**Explicitement exclu** (hors périmètre assumé, voir §11) : comptes utilisateurs, authentification, espace personnel, téléchargement des images ISO, support multilingue, publicité ou monétisation, application mobile native, **catalogue de modèles de processeurs et de cartes graphiques** (voir §6.2).

### 1.4 Public cible

Utilisateur de Windows, non spécialiste, curieux de Linux mais sans connaissance des distributions. L'interface doit rester compréhensible sans vocabulaire technique préalable.

### 1.5 Positionnement face aux modèles de langage

Un modèle de langage traite ce même besoin, gratuitement et avec une couverture plus large. Le projet ne prétend pas le surpasser. Trois différences de nature justifient néanmoins un outil déterministe.

**Traçabilité.** Chaque valeur du catalogue provient d'une source identifiée et citable. Lorsque l'application annonce qu'une distribution exige 2 Go de mémoire, ce chiffre est repris de la documentation officielle du projet et peut être vérifié. Un modèle de langage peut produire une valeur plausible mais inexacte, sans moyen de distinguer les deux cas.

**Reproductibilité.** La même configuration produit toujours exactement le même classement, ce qui autorise la comparaison dans le temps et la vérification par un tiers.

**Auditabilité.** Les pondérations sont publiées (§2.3) et les critères d'attribution des notes documentés (`docs/grille-de-codage.md`). Un utilisateur en désaccord peut identifier le critère responsable.

S'y ajoutent des propriétés opérationnelles : coût nul par requête, réponse médiane d'environ 0,1 s (`docs/mesures/nf-01.md`), aucune dépendance à un service tiers, aucune donnée transmise à l'extérieur.

Le choix du domaine fonctionnel reste par ailleurs, dans le cadre de cette unité d'enseignement, un support. Les acquis évalués portent sur l'architecture micro-services, l'implémentation et l'interchangeabilité de la base de données, le déploiement et la chaîne d'intégration continue.

---

## 2. Besoins fonctionnels détaillés

### 2.1 Récits utilisateur

| ID | En tant que… | je veux… | afin de… |
|---|---|---|---|
| US-01 | visiteur | décrire les caractéristiques de ma machine sans chercher un modèle exact | renseigner ma configuration sans connaissance technique |
| US-02 | visiteur | coller mon rapport DxDiag | éviter une saisie fastidieuse |
| US-03 | visiteur | savoir où trouver ce DxDiag | pouvoir utiliser US-02 |
| US-04 | visiteur | répondre à un questionnaire court | obtenir un conseil adapté à mon usage réel |
| US-05 | visiteur | recevoir plusieurs distributions classées | comparer et choisir |
| US-06 | visiteur | comprendre **pourquoi** telle distribution m'est proposée | avoir confiance dans le conseil |
| US-07 | visiteur | connaître les alternatives Linux à mes logiciels | évaluer le coût réel de la migration |
| US-08 | administrateur | consulter les recommandations générées | ajuster les pondérations du moteur |

### 2.2 Règles de gestion

- **RG-01** — Une recommandation est toujours produite. Si rien ne garantit qu'une distribution convient à la machine (aucune n'est compatible, ou les seules compatibles ne publient aucune exigence minimale), l'application retourne les distributions les plus légères avec un avertissement explicite. Elle ne propose pas de distribution 64 bits à une machine 32 bits, tant que le catalogue contient une distribution 32 bits.
- **RG-02** — Trois distributions au maximum sont présentées.
- **RG-03** — Chaque distribution retournée est accompagnée des motifs ayant contribué à son score.
- **RG-04** — Le rapport DxDiag n'est jamais stocké. Seules les valeurs extraites sont conservées le temps du traitement.
- **RG-05** — Aucune donnée nominative n'est collectée.

### 2.3 Spécification du moteur de recommandation

Aucune distribution ne possède de score prédéfini. Les points sont calculés à chaque demande, par confrontation des caractéristiques stockées aux réponses de l'utilisateur. Une même distribution obtient donc des scores très différents selon le profil.

**Phase 1 — Filtres éliminatoires.** Une distribution est écartée si la machine ne satisfait pas ses exigences minimales :

```
ram_utilisateur_mb        >= distribution.min_ram_mb
stockage_utilisateur_gb   >= distribution.min_storage_gb
frequence_utilisateur_mhz >= distribution.min_cpu_mhz
coeurs_utilisateur        >= distribution.min_cpu_cores
si architecture 32 bits : distribution.supports_32bit = true
```

**Exigences non publiées.** Certains projets ne documentent pas toutes leurs exigences minimales : dans le catalogue actuel, neuf distributions sur quatorze ne publient ni fréquence ni nombre de cœurs. Ces colonnes sont donc nullables, et **une exigence inconnue n'élimine jamais** : `NULL` signifie « non documenté », non « zéro ». Le choix est assumé ; l'option inverse, écarter en cas de doute, aurait vidé le catalogue.

**Phase 2 — Score pondéré** sur les distributions survivantes :

| Critère | Calcul | Amplitude |
|---|---|---|
| Adéquation à l'usage | `(moyenne(weight) − 1) / 4 × 40` sur les usages cochés | 0 à +40 |
| Écart de compétence | `−10 × \|difficulty_level − niveau_déclaré\|` | −40 à 0 |
| Confort matériel | `+10` si RAM ≥ `recommended_ram_mb` | 0 à +10 |
| Pilotes graphiques | Table de correspondance ci-dessous | −15 à +10 |
| Légèreté | `+10` si l'utilisateur la demande et si la distribution est légère (table ci-dessous) | 0 à +10 |

**Critère de l'écart de compétence — symétrie assumée.** La valeur absolue pénalise l'écart dans les deux sens : une distribution plus facile que le niveau déclaré est pénalisée autant qu'une distribution plus difficile du même écart. Le critère mesure donc l'**adéquation** et non la seule difficulté. Le meilleur résultat possible est zéro, atteint lorsque la difficulté égale exactement le niveau déclaré ; il n'existe aucun bonus sur ce critère. Un traitement asymétrique — `max(0, difficulté − niveau)`, qui ne pénaliserait que le dépassement — a été envisagé et écarté : il reviendrait à considérer qu'aucune distribution n'est jamais trop simple, ce que l'intention d'apprentissage évoquée au §11 contredit.

**Critère du confort matériel — valeurs binaires.** Ce critère ne prend que deux valeurs, 0 ou +10 ; aucune valeur intermédiaire n'existe. Une machine dont la mémoire se situe entre le minimum et le recommandé obtient 0. L'effet de seuil est assumé : ce critère ne pèse que 10 points sur une étendue de 125, et lisser la transition compliquerait la formule pour un gain négligeable. Lorsque la mémoire recommandée n'est pas publiée, le critère vaut 0 : on ne peut pas affirmer qu'une machine dépasse un seuil qui n'existe pas.

**Critère des pilotes graphiques — table de correspondance.** Le critère est exprimé sous forme de table plutôt qu'en prose, afin qu'aucune combinaison ne reste indéfinie.

Carte AMD ou Intel, ne requérant aucun pilote propriétaire : **0 point** dans tous les cas.

Carte requérant un pilote propriétaire (NVIDIA) :

| Niveau déclaré | La distribution fournit le pilote | Elle ne le fournit pas |
|---|---|---|
| 1 – 2 | **+10** | **−15** |
| 3 – 5 | **+5** | **0** |

Justification : pour un utilisateur débutant, la fourniture du pilote fait la différence entre un système immédiatement fonctionnel et un abandon ; pour un utilisateur autonome, il s'agit d'une commodité mineure, et son absence ne constitue pas un obstacle. Une formulation en prose laissait le cas d'un niveau intermédiaire avec pilote non fourni sans valeur définie, et accordait le bonus maximal à un utilisateur expert que cette commodité n'intéresse pas.

Chaque case de cette table fait l'objet d'un test unitaire dédié, garantissant qu'aucune situation n'est omise.

**Critère de légèreté : table de correspondance.** Le questionnaire comporte une case facultative, « Je veux un système léger et réactif, quelle que soit ma machine » (§2.4). Le critère croise cette réponse avec le fait `is_lightweight` de la distribution (§6.2) :

| | Distribution légère | Distribution non légère |
|---|---|---|
| Case cochée | **+10** | **0** |
| Case non cochée | **0** | **0** |

Le critère n'agit que sur demande et ne retire jamais de points : pour un utilisateur qui ne coche pas la case, le score brut et le classement sont exactement ceux que donneraient les quatre autres critères. L'amplitude est volontairement bornée à 10 points, le quart du critère d'usage : le souhait départage des distributions proches, il ne compense pas un écart d'usage important. Enfin, `is_lightweight` traduit une vocation annoncée par le projet et non de faibles exigences matérielles, que la phase 1 et le confort matériel prennent déjà en compte (grille de codage, §5.6).

Comme pour les pilotes, chaque case de la table a son test unitaire.

Les amplitudes constituent le véritable choix d'analyse. Usage et compétence pèsent à égalité : ce sont les deux dimensions que le questionnaire existe pour capter. Les pilotes viennent ensuite, leur effet étant réel mais limité aux possesseurs de matériel concerné. Le confort matériel et la légèreté ferment la marche : le premier parce que le matériel ne discrimine presque rien sur une machine récente (les filtres de la phase 1 traitent déjà ce point), la seconde parce qu'elle exprime une préférence et non un besoin.

Le critère d'usage retient une **moyenne** et non une somme : une somme ferait croître le score avec le simple nombre de cases cochées, un utilisateur sélectionnant cinq usages obtenant jusqu'à 200 points sur ce seul critère et écrasant tous les autres.

Il applique en outre une **normalisation min-max** plutôt qu'une multiplication par un coefficient. La note minimale de l'échelle valant 1 et non 0, un coefficient multiplicatif attribuerait un plancher de points à une distribution jugée inadaptée à tous les usages cochés, et réduirait l'étendue effective du critère. La forme générale retenue est :

```
(valeur − minimum) / (maximum − minimum) × amplitude
```

Elle reste valable si l'étendue de l'échelle de notation venait à changer.

Deux cas limites sont traités explicitement dans le code : aucun usage coché rend 0 sur ce critère, et un code d'usage absent de la matrice compte pour le poids minimal — un trou de documentation doit peser **contre** la distribution plutôt que passer inaperçu.

**Phase 3 — Normalisation et restitution.** Le score brut s'étend de −55 à +70, soit une étendue de 125 points :

```
score_final = (score_brut + 55) / 125 × 100
```

Cette transformation est affine et croissante : elle **ne modifie aucun classement** et sert uniquement à l'affichage, un score négatif n'ayant pas de sens pour l'utilisateur. Le tri est d'ailleurs opéré sur le score brut.

**Départage des égalités.** À score brut égal, la distribution qui demande le moins de RAM passe devant, puis celle qui demande la plus faible fréquence de processeur ; le nom, puis l'identifiant, rendent l'ordre total. À mérite égal, le critère favorise la distribution qui fonctionnera sur le plus de machines. Une exigence non publiée passe en dernier. C'est l'inverse de la phase 1, où elle n'élimine jamais : faute d'information, une distribution ne doit être ni écartée ni avantagée. Le résultat ne dépend donc plus de l'ordre dans lequel la base renvoie le catalogue. La règle est implémentée par `ScoringEngine.RANKING` et vérifiée par `ScoringEngineTest`.

Le minimum correspond à 0 (usage) − 40 (compétence) + 0 (confort) − 15 (pilotes) + 0 (légèreté), le maximum à 40 + 0 + 10 + 10 + 10. Avant l'ajout du critère de légèreté, le maximum était de +60 et l'étendue de 115 points : à score brut égal, le score affiché est donc légèrement plus bas qu'auparavant, sans effet sur l'ordre. Conséquence à connaître : un score de 100 suppose que tous les bonus s'appliquent. Un utilisateur qui ne coche pas la case de légèreté ne peut pas dépasser 92, soit (60 + 55) / 125.

Les trois meilleurs résultats sont retournés, accompagnés de la liste des critères ayant effectivement contribué à leur score (RG-03). Un critère ne produit un motif que lorsqu'il porte une information. Les critères dont l'échelle commence à zéro — usage, confort matériel, légèreté — restent muets quand leur contribution est nulle : il n'y a rien à annoncer à l'utilisateur. Le critère d'écart de compétence a l'échelle inverse, de −40 à 0 : une valeur nulle y signifie une correspondance exacte entre la difficulté de la distribution et le niveau déclaré, soit l'information la plus favorable du barème. Elle produit donc un motif. Le motif de légèreté, « Un système léger et réactif, comme vous l'avez demandé. », n'apparaît ainsi que lorsque le bonus est accordé.

**Motif d'usage.** Quand le critère d'usage contribue au score, l'interface nomme chaque usage coché et dit à quel point la distribution le couvre, d'après sa note dans la grille de codage (§4.5) : « Bien adaptée pour : bureautique. », « Pas adaptée pour : usage scolaire. ». Une phrase unique fondée sur la moyenne pouvait annoncer comme adapté un usage noté 1. Seul le texte change : le score et le classement sont les mêmes. Il est produit par `UsageFormatter`, hors du moteur.

**Exemple de déroulement.** Utilisateur déclarant 8192 Mo de RAM, 256 Go de stockage, un processeur à 2400 MHz et 4 cœurs, une carte NVIDIA, un niveau de compétence de 2, et cochant « bureautique » et « création multimédia », sans cocher la case de légèreté. Les quatorze distributions du catalogue passent la phase 1.

Le calcul complet des trois premières :

| | Manjaro | Xubuntu | Ubuntu Studio |
|---|---|---|---|
| Usage | (4−1)/4 × 40 = **+30** | (3,5−1)/4 × 40 = **+25** | (4,5−1)/4 × 40 = **+35** |
| Compétence | −10 × \|2−2\| = **0** | −10 × \|1−2\| = **−10** | −10 × \|1−2\| = **−10** |
| Confort matériel | 8192 ≥ 4096 : **+10** | 8192 ≥ 2048 : **+10** | 8192 < 16384 : **0** |
| Pilotes | fournis : **+10** | fournis : **+10** | fournis : **+10** |
| Légèreté *(case non cochée)* | 0 | 0 | 0 |
| Score brut | **50** | **35** | **35** |
| **Score final** | (50+55)/125 × 100 = **84** | (35+55)/125 × 100 = **72** | (35+55)/125 × 100 = **72** |

Le classement entier :

| Rang | Distribution | Usage | Compétence | Confort | Pilotes | Score brut | Score final |
|---|---|---|---|---|---|---|---|
| 1 | **Manjaro** | +30 | 0 | +10 | +10 | 50 | **84** |
| 2 | **Xubuntu** | +25 | −10 | +10 | +10 | 35 | **72** |
| 3 | **Ubuntu Studio** | +35 | −10 | 0 | +10 | 35 | **72** |
| 4 | Bazzite | +25 | 0 | 0 | +10 | 35 | 72 |
| 5 | CachyOS | +30 | −20 | +10 | +10 | 30 | 68 |
| 6 | Ubuntu | +30 | −10 | 0 | +10 | 30 | 68 |
| 7 | Zorin OS Education | +25 | −10 | 0 | +10 | 25 | 64 |
| 8 | MX Linux | +25 | 0 | +10 | −15 | 20 | 60 |
| 9 | Arch Linux | +20 | −20 | 0 | +10 | 10 | 52 |
| 10 | Fedora Workstation | +25 | −10 | +10 | −15 | 10 | 52 |
| 11 | antiX | +20 | −10 | +10 | −15 | 5 | 48 |
| 12 | Linux Mint | +30 | −10 | 0 | −15 | 5 | 48 |
| 13 | Debian | +25 | −20 | +10 | −15 | 0 | 44 |
| 14 | Gentoo | +20 | −30 | 0 | −15 | −25 | 24 |

Les trois résultats retournés sont donc Manjaro, Xubuntu et Ubuntu Studio. Trois distributions sont à égalité pour les deux dernières places (72) : elles sont départagées par la RAM minimale, 1 024 Mo pour Xubuntu, 4 096 pour Ubuntu Studio et 8 192 pour Bazzite, qui reste quatrième (phase 3).

Avant la migration V12, CachyOS était deuxième (76). Sa difficulté est passée de 3 à 4, parce que son installateur fait choisir l'environnement de bureau (registre des attributions, §3) : elle perd 10 points (68) et Ubuntu Studio prend la troisième place. Manjaro est première parce qu'elle est la seule à réunir une difficulté égale au niveau déclaré, les pilotes fournis et une mémoire recommandée atteinte.

**Le même profil, case de légèreté cochée.** Seules Xubuntu et antiX sont légères : elles gagnent 10 points, les douze autres scores ne bougent pas.

| | Score brut | Score final | Rang |
|---|---|---|---|
| Manjaro | **50** | **84** | 1 |
| Xubuntu | 35 + 10 = **45** | **80** | 2 |
| Ubuntu Studio | **35** | **72** | 3 |

Xubuntu, à égalité avec Ubuntu Studio sans la case, prend 10 points d'avance sur elle, mais ne passe pas devant Manjaro, qui en avait 15 de plus : le souhait départage des distributions proches, sans renverser les autres critères. antiX passe de 48 à 56 et reste hors des trois résultats.

**Un profil avancé et une machine 32 bits.** Deux profils que le catalogue ne savait pas servir avant V11 :

| Profil | Résultats |
|---|---|
| Niveau 5, développement, 16 384 Mo de RAM, sans carte NVIDIA | Debian (68), CachyOS (68), Fedora Workstation (68) |
| Niveau 1, bureautique, machine 32 bits de 1 024 Mo, case de légèreté cochée | antiX (60), Gentoo (28) |

Le premier profil illustre la règle de départage : à égalité, l'ordre suit la RAM minimale (1 024, 3 072, puis 4 096). Gentoo, seule distribution de niveau 5, obtient aussi 68, mais elle ne publie pas de RAM minimale : elle passe quatrième et n'est pas retournée. Le second ne reçoit que deux résultats, parce que seules antiX et Gentoo acceptent une machine 32 bits.

**Le repli RG-01.** Une liste de distributions compatibles qui n'est pas vide ne prouve pas que la machine convient : Gentoo et Manjaro ne publient aucune exigence minimale, donc elles passent la phase 1 quelles que soient la mémoire et la place disponibles. Le repli se déclenche donc dès qu'aucune distribution compatible ne publie au moins un minimum (RAM, stockage, fréquence ou nombre de cœurs). L'interface affiche alors l'avertissement, et aucune carte n'est présentée comme recommandée.

Le repli retient les trois distributions qui demandent le moins de RAM, une RAM non publiée comptant pour zéro, puis les classe par score. À RAM égale, le score et la règle de départage décident. L'architecture reste éliminatoire : une machine peut manquer de peu un seuil de mémoire, mais une distribution 64 bits ne démarre pas sur un processeur 32 bits.

| Machine | Résultats, avec avertissement |
|---|---|
| Niveau 1, bureautique, 32 bits, 256 Mo de RAM, case de légèreté cochée | antiX (52), Gentoo (28) |
| L'exemple ci-dessus (niveau 2), avec 1 Go de stockage | Manjaro (84), Arch Linux (52), Gentoo (24) |

Un score élevé ne contredit pas l'avertissement : il mesure l'adéquation au profil, pas la capacité de la machine.

Les chiffres de cette section sont vérifiés par `SpecificationExampleTest`, qui lit le vrai catalogue : une migration qui les change fait échouer la CI.

**Un résultat contre-intuitif, et ce qu'il révèle.** Linux Mint, réputée la plus accessible aux débutants, n'arrive que douzième sur quatorze, derrière Fedora Workstation, pour un profil de niveau 2. Deux causes sont isolables. La première : elle perd 15 points parce qu'elle **ne fournit pas** les pilotes propriétaires, alors que le relevé du catalogue note qu'ils s'installent aisément depuis son gestionnaire de pilotes. La seconde : depuis la version 22.3, le projet ne publie plus de configuration recommandée, et une valeur non publiée ne rapporte pas le bonus de confort. Un manque de documentation de l'éditeur pèse donc contre la distribution, ce qui est voulu (§2.3, phase 2) mais mérite d'être su. Le critère ne distingue que deux états — fourni, non fourni — là où la réalité en compte trois : fourni d'origine, installable en quelques clics, installable en ligne de commande. Remplacer le booléen `ships_proprietary_drivers` par une échelle à trois niveaux constitue l'amélioration la plus rentable identifiée à ce stade. Le résultat n'est pas tenu pour une erreur : « facile à installer » n'est pas « déjà installé », et un débutant équipé d'une carte NVIDIA rencontrera bien un affichage dégradé au premier démarrage.

**Analyse de sensibilité.** Le même profil déclaré au niveau 3 produit un classement différent : CachyOS, cinquième au niveau 2, passe en tête (72), à égalité avec Fedora Workstation (72), dixième au niveau 2, et Manjaro (72). Le niveau déclaré est donc la question la plus déterminante du questionnaire : il intervient dans deux critères sur cinq. La RAM minimale les départage : 3 072 Mo pour CachyOS, 4 096 pour Fedora Workstation, et Manjaro, qui n'en publie pas, passe en dernier (phase 3).

**Robustesse des notes (NF-06).** L'analyse a été étendue à vingt profils représentatifs et à toutes les notes du catalogue, chacune modifiée de ±1. Sur les quatorze distributions, 187 essais sur 3 160 (5,9 %) changent les trois distributions recommandées, contre 47 sur 1 260 (3,7 %) avec les six précédentes. NF-06 n'est donc pas satisfaite au sens strict, et l'élargissement du catalogue a rendu le classement un peu moins stable, parce que les scores sont plus serrés : douze profils sur vingt ont une égalité à la troisième place, contre cinq. L'effet reste limité : une seule distribution est remplacée à chaque fois, le plus souvent la troisième (141 cas sur 187), et la première recommandée ne sort du trio que dans 9 essais. Une erreur sur la difficulté est près de cinq fois plus risquée qu'une erreur sur un poids d'usage (18 % des essais contre 4 %). Les notes les plus sensibles sont des difficultés, celle de Manjaro en tête. Celle de CachyOS a été tranchée par la migration V12 ; celles de Manjaro et de MX Linux, que le registre signale comme hésitantes, sont les premières à consolider. Les profils, les cas instables et les corrections envisagées sont détaillés dans `docs/mesures/nf-06.md` ; les nombres par profil sont vérifiés par `SensitivityAnalysisTest`.

Les coefficients du moteur (`USAGE_AMPLITUDE`, `SKILL_PENALTY_PER_LEVEL`, `COMFORT_BONUS`, `LIGHTWEIGHT_BONUS`, les bornes de normalisation) sont déclarés en constantes nommées dans `ScoringEngine`, regroupées en tête de classe. Leur externalisation dans un fichier de configuration est identifiée comme amélioration (§11) mais n'est pas implémentée : la modification d'un coefficient exige aujourd'hui une recompilation.

### 2.4 Cas d'usage du questionnaire

Les cinq entrées de la table `use_case` :

| `code` | `label` affiché |
|---|---|
| `OFFICE` | Bureautique et navigation |
| `GAMING` | Jeux vidéo |
| `CREATIVE` | Création multimédia (image, photo, vidéo) |
| `DEVELOPMENT` | Développement et programmation |
| `EDUCATION` | Usage scolaire et éducatif |

Trois tests ont présidé à cette sélection, détaillés dans `docs/grille-de-codage.md` : chaque cas d'usage doit produire des notes réellement différentes selon les distributions ; chaque distribution du catalogue doit pouvoir l'emporter sur au moins un cas d'usage ; et aucun axe ne doit mesurer ce qu'un autre critère du score mesure déjà.

Ce troisième test a conduit à écarter un axe `LEARNING` (« apprendre et maîtriser Linux ») initialement retenu : une distribution adaptée à l'apprentissage du système est par construction une distribution exigeante, donc à `difficulty_level` élevé. L'axe aurait compté la difficulté une seconde fois. Le premier codage du catalogue l'a confirmé, les notes attribuées suivant la vocation pédagogique et non l'exigence technique. Il a été remplacé par `EDUCATION`, qui décrit ce qui était réellement mesuré.

Un sixième axe, `LEGACY_HARDWARE` (« je veux un système le plus léger possible »), a également été écarté (décision #72, grille de codage §4.3). Entré dans la moyenne des poids, il aurait pu peser jusqu'à +40 points, alors que la phase 1 et le confort matériel avantagent déjà les distributions peu exigeantes sur une machine modeste.

Le besoin est réel, mais c'est une **intention** et non un usage. Il fait donc l'objet d'une question distincte, une case à cocher facultative et décochée par défaut :

> « Je veux un système léger et réactif, quelle que soit ma machine »

La réponse est transmise à `POST /api/v1/recommendations` dans le champ booléen `prefersLightweight` ; un appel sans ce champ équivaut à une case non cochée. Son effet sur le score est décrit au §2.3 (critère de légèreté).

### 2.5 Contrainte de cohérence entre la difficulté et le questionnaire

Le score de compétence calcule `−10 × |difficulty_level − niveau_déclaré|`. Cette soustraction n'a de sens que si les deux termes sont exprimés sur la même échelle, avec les mêmes définitions.

En conséquence, **les cinq descripteurs de la grille de difficulté constituent, mot pour mot, les cinq réponses proposées à l'utilisateur** à la question portant sur son niveau. Toute modification de l'un doit être répercutée sur l'autre.

---

## 3. Besoins non fonctionnels

| ID | Exigence | Critère mesurable |
|---|---|---|
| NF-01 | Temps de réponse du moteur | < 2 s au 95ᵉ centile |
| NF-02 | Disponibilité publique | URL accessible sans authentification |
| NF-03 | Portabilité de la base | Bascule MySQL ↔ MongoDB par variable d'environnement, sans modification du code métier |
| NF-04 | Accessibilité | HTML sémantique, formulaires étiquetés, navigation au clavier |
| NF-05 | Couverture de test | Le moteur de recommandation est couvert par des tests unitaires |
| NF-06 | Robustesse du classement | Une variation de ±1 sur toute note du catalogue ne modifie pas les trois distributions recommandées, sur un jeu de profils représentatifs |
| NF-07 | Traçabilité des données | Chaque note attribuée manuellement est consignée avec son critère déclenchant et sa source |
| NF-08 | Traçabilité des versions | Chaque version déployée correspond à une image Docker versionnée et à une release GitHub |
| NF-09 | Maintenabilité | Code commenté, nommage cohérent, découpage en couches explicite |

---

## 4. Architecture

### 4.1 Vue d'ensemble

```
┌──────────────────────────────────────────┐
│  Navigateur                              │
└────────────────┬─────────────────────────┘
                 │ HTTP
┌────────────────▼─────────────────────────┐
│  COUCHE INTERFACE                        │
│  linux-reco-web  (React + Vite, nginx)   │
└────────────────┬─────────────────────────┘
                 │ REST / JSON
     ┌───────────┴────────────┐
     │                        │
┌────▼──────────────┐  ┌──────▼─────────────────┐
│ COUCHE APPLICATIVE│  │ COUCHE APPLICATIVE     │
│ catalog-service   │◄─┤ recommendation-service │
│ (Spring Boot)     │  │ (Spring Boot)          │
│ — catalogue       │  │ — moteur de scoring    │
│ — persistance     │  │ — parsing DxDiag       │
└────┬──────────────┘  │ — SANS ÉTAT            │
     │                 └────────────────────────┘
┌────▼──────────────┐
│ COUCHE DONNÉES    │
│MySQL 8.4 ⇄ MongoDB│
└───────────────────┘
```

Ce schéma décrit l'architecture en place. L'interface appelle les deux services, toujours par le relais de nginx : `/api/v1/use-cases`, `/api/v1/distributions` (fiche d'une distribution, F5) et `/api/v1/applications` (répertoire des logiciels, F6) vont à `catalog-service`, les autres routes à `recommendation-service`, qui interroge lui-même `catalog-service`. Le navigateur ne voit qu'une seule origine : `catalog-service` n'a donc besoin d'aucune configuration CORS. Seules les routes du catalogue utiles à l'interface sont relayées.

Trois rôles distincts composent la couche d'interface : **React** est la bibliothèque dans laquelle l'interface est écrite, **Vite** l'outil qui convertit ce code en fichiers interprétables par un navigateur, **nginx** le serveur qui les délivre.

### 4.2 Décomposition en micro-services

**`catalog-service`** — Détient le catalogue et **l'exclusivité de l'accès à la base de données**. Il expose les distributions, les cas d'usage, les applications et leurs alternatives, et persiste les sessions de recommandation.

**`recommendation-service`** — Applique l'algorithme de scoring et analyse les rapports DxDiag. Il est **entièrement sans état** : il ne conserve rien en mémoire entre deux requêtes, chaque appel contenant l'intégralité des données nécessaires. Il interroge `catalog-service` en HTTP et ne possède aucune connexion à la base.

**L'historisation ne bloque jamais la recommandation.** Après chaque calcul, `recommendation-service` confie l'envoi de la session à un autre fil d'exécution et répond aussitôt au visiteur. Si `catalog-service` refuse, tarde ou ne répond pas, un avertissement est journalisé et la session est perdue : une statistique manquante est préférable à une recommandation manquante. La file d'attente est limitée à cent envois et chaque appel à cinq secondes, pour qu'une panne prolongée ne sature pas le service.

Les deux services sont empaquetés séparément, versionnés séparément et peuvent s'exécuter sur deux machines distinctes, conformément à la consigne.

**Justification du découpage.** Il suit une séparation des responsabilités nette : d'un côté la donnée de référence, de l'autre la logique métier. Le caractère sans état de `recommendation-service` autorise une montée en charge horizontale et rend ses tests triviaux — mêmes entrées, mêmes sorties, sans contexte à initialiser. Ce découpage présente en outre un bénéfice direct pour le projet : concentrer toute la persistance dans un seul service divise par deux le travail d'implémentation des adaptateurs de base de données (§5.3).

**Limite assumée.** Une approche micro-services orthodoxe attribuerait à chaque service sa propre base. Nous nous en écartons délibérément : le volume de données ne le justifie pas et la complexité opérationnelle ajoutée dépasse le cadre du cours. Nous évitons en revanche l'anti-pattern véritablement problématique — la *base partagée*, où plusieurs services écrivent dans les mêmes tables — puisqu'un seul service détient l'accès aux données.

### 4.3 Contrats d'interface

**`catalog-service`**

| Méthode | Route | Rôle | État |
|---|---|---|---|
| GET | `/api/v1/distributions` | Distributions et leurs exigences | Disponible |
| GET | `/api/v1/use-cases` | Cas d'usage du questionnaire | Disponible |
| GET | `/api/v1/applications` | Logiciels référencés | Disponible |
| GET | `/api/v1/applications/{id}/alternatives` | Alternatives Linux d'un logiciel | Disponible |
| POST | `/api/v1/sessions` | Historisation d'une recommandation | Disponible |
| GET | `/actuator/health` | Sonde de santé | Disponible |

**`recommendation-service`**

| Méthode | Route | Rôle | État |
|---|---|---|---|
| POST | `/api/v1/recommendations` | Calcule et retourne le classement | Disponible |
| POST | `/api/v1/hardware/parse-dxdiag` | Extrait la configuration d'un rapport DxDiag | Disponible |
| GET | `/actuator/health` | Sonde de santé | Disponible |

Le segment `v1` désigne la **version du contrat d'interface**, et non une base de données ni un numéro de version du logiciel. Il autorise la publication ultérieure d'un `/api/v2` incompatible tout en laissant fonctionner les clients existants pendant la transition.

La base de données porte le nom **`linux_distro_reco`**. Dans le code, ce nom n'apparaît qu'à un seul endroit, la chaîne de connexion de `catalog-service`, où il sert de valeur par défaut à la variable `DB_NAME` :

```yaml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:linux_distro_reco}
```

`docker-compose.yml` le reprend deux fois : pour créer la base (`MYSQL_DATABASE`) et pour la transmettre au service (`DB_NAME`).

La route `/actuator/health`, fournie par le module Spring Boot Actuator, renvoie l'état de l'application et vérifie au passage la connexion à la base. Elle sert de sonde de démarrage à `docker-compose` et de vérification rapide du service déployé. Seul cet endpoint est exposé, à l'exclusion des autres routes d'Actuator susceptibles de divulguer la configuration.

---

## 5. Justification des choix techniques

### 5.1 Tableau de synthèse

| Domaine | Retenu | Alternatives examinées | Motif |
|---|---|---|---|
| Langage applicatif | Java 21 (LTS) | C#, Node.js, Python | Recommandé par le chargé de cours ; typage statique ; support à long terme |
| Framework applicatif | Spring Boot 4.1.2 | Quarkus, Micronaut, Express | Recommandé ; intègre nativement Spring Data, Flyway, Actuator ; documentation abondante |
| Gestion de build | Maven | Gradle | Configuration déclarative, plus lisible pour une première expérience |
| Framework d'interface | React 18 + Vite | Angular, Vue, Svelte | Recommandé ; Vite offre un temps de démarrage très court en développement |
| Langage d'interface | JavaScript (JSX) | TypeScript | L'équipe découvre React ; superposer l'apprentissage d'un système de types à celui du framework aurait multiplié les obstacles sur un périmètre d'interface restreint. Le passage à TypeScript est identifié comme amélioration (§11) |
| Base relationnelle | MySQL 8.4 LTS | PostgreSQL, MariaDB | SQL conseillé ; modèle fortement relationnel ; outillage graphique accessible |
| Base alternative | MongoDB 7 | Redis, PostgreSQL | Paradigme radicalement différent : c'est ce contraste qui **prouve** l'indépendance de l'application vis-à-vis du stockage |
| Migrations | Flyway | Liquibase | Explicitement cité dans les consignes ; migrations en SQL pur |
| Tests | JUnit 6 (Jupiter) + AssertJ + ArchUnit + Testcontainers | TestNG ; base H2 embarquée | Standard de l'écosystème Spring Boot ; ArchUnit vérifie l'architecture hexagonale ; Testcontainers exécute les migrations et l'adaptateur JPA sur le même MySQL 8.4 que la production, là où une base embarquée masquerait les écarts de dialecte |
| Conteneurisation | Docker + docker-compose | Podman | Requis ; compose toléré par les consignes |
| Intégration continue | GitHub Actions | GitLab CI, Jenkins | Fortement conseillé ; intégré au dépôt |
| Versionnage | release-please | semantic-release | Fortement conseillé ; génère automatiquement le journal des modifications |
| Registre d'images | Docker Hub | GHCR | Publication publique, téléchargement sans authentification ; registre utilisé par défaut par Docker |
| Éditeur | VS Code | IntelliJ IDEA | Choix de l'équipe ; extensions Java et React matures |

Java et Spring Boot ne sont pas deux options alternatives : Spring Boot est un cadre applicatif écrit en Java, et le code produit avec lui est du Java. Les deux services sont donc écrits dans le même langage avec le même cadre, `catalog-service` en exploitant une plus grande part (Spring Data, Flyway) que `recommendation-service`, qui n'accède pas à la base.

Le moteur de scoring lui-même est écrit en **Java sans aucune annotation de framework** : c'est de la logique métier, elle ne doit pas dépendre de l'infrastructure, et cette indépendance rend son test unitaire immédiat.

### 5.2 Organisation du dépôt

Un **dépôt unique** regroupe les trois composants :

```
linux-recommendation/
├── catalog-service/
├── recommendation-service/
├── web/
├── deploiement/
│   └── deployer-linuxreco.sh
├── docs/
│   ├── cahier-des-charges.md
│   ├── note-technique-algorithme-et-base.md
│   ├── grille-de-codage.md
│   ├── registre-des-attributions.md
│   ├── releve-des-distributions.xlsx
│   ├── securite.md
│   ├── consulter-les-sessions.md
│   ├── demo-bascule.md
│   ├── demo-bascule.ps1
│   ├── essais/
│   │   ├── consigne.md
│   │   └── resultats.md
│   ├── images/
│   └── mesures/
│       ├── nf-01.md
│       ├── nf-04.md
│       └── nf-06.md
├── .github/
│   └── workflows/
├── docker-compose.yml
├── docker-compose.prod.yml
├── release-please-config.json
├── .release-please-manifest.json
├── .env.example
├── .gitattributes
├── .gitignore
├── CONTRIBUTING.md
├── LICENSE
└── README.md
```

**Motif.** Une équipe de deux personnes ne tire aucun bénéfice de la dispersion en dépôts multiples : un changement de contrat d'API y exigerait deux *pull requests* coordonnées. Le dépôt unique garantit qu'une révision donnée décrit un état cohérent de l'ensemble. Les services restent construits, versionnés et déployés séparément.

### 5.3 Indépendance vis-à-vis de la base de données

C'est l'exigence la plus structurante du projet (critère AA n°2), et elle conditionne l'organisation du code de `catalog-service`.

**Le principe, en une phrase.** Le code métier doit pouvoir récupérer la liste des distributions **sans savoir d'où elle vient**. Deux formulations possibles :

> *(a)* Le code dit : « MySQL, donne-moi la liste. » Le code connaît MySQL ; changer de base impose de le réécrire.
> *(b)* Le code dit : « Toi, qui que tu sois, qui es chargé du stockage : donne-moi la liste. » Le code ignore qui répond ; remplacer le répondeur ne change rien.

La formulation (b) s'obtient en trois éléments : une classe décrivant l'objet métier, une **interface** décrivant ce qu'on doit savoir faire (le *port*, comparable à une fiche de poste), et une ou plusieurs **implémentations** techniques de cette interface (les *adaptateurs*, comparables aux employés qui occupent le poste). Le code métier ne référence jamais que l'interface.

**L'écueil à éviter.** L'usage spontané de Spring Boot consiste à annoter les classes métier avec `@Entity` et à injecter directement un `JpaRepository` dans les services. Le code métier devient alors indissociable de JPA, et changer de base impose de le réécrire.

**Organisation retenue (architecture hexagonale, ports et adaptateurs) :**

```
catalog-service/src/main/java/…/
├── domain/                 modèle métier — classes ordinaires, sans annotation
│   ├── model/              Distribution, Application, UseCase…
│   └── port/               interfaces : DistributionRepository…
├── application/            services métier — ne dépendent que des interfaces
└── infrastructure/
    ├── rest/               contrôleurs REST
    └── persistence/
        ├── jpa/            @Entity + implémentation JPA des ports + mappeurs
        └── mongo/          @Document + implémentation Mongo des ports + mappeurs
```

Le **port** est une interface définie par le domaine :

```java
public interface DistributionRepository {
    List<Distribution> findAll();
    Optional<Distribution> findById(Long id);
}
```

Chaque **adaptateur** l'implémente pour une technologie donnée, et est activé par un profil Spring :

```java
@Repository
@Profile("mysql")
public class JpaDistributionRepositoryAdapter implements DistributionRepository { … }

@Repository
@Profile("mongo")
public class MongoDistributionRepositoryAdapter implements DistributionRepository { … }
```

La bascule s'opère par une seule variable d'environnement :

```yaml
environment:
  SPRING_PROFILES_ACTIVE: mongo   # au lieu de : mysql
```

**Trois règles non négociables :**

1. Aucune classe du paquetage `domain` ne porte d'annotation de persistance.
2. Les entités JPA et les documents Mongo sont des classes **distinctes**, converties vers le domaine par des mappeurs dédiés. Mutualiser une même classe pour les deux technologies rétablirait le couplage que l'architecture vise à supprimer.
3. Le code métier ne référence jamais qu'une interface de port.

**Démonstration prévue pour la défense.** Redémarrer la pile avec `SPRING_PROFILES_ACTIVE=mongo` et constater un comportement fonctionnel identique, sans recompilation ni modification d'une seule ligne de logique métier. Le script `docs/demo-bascule.ps1` l'automatise ; son déroulé est dans `docs/demo-bascule.md`.

### 5.4 Gestion de l'évolution du schéma

**Le problème à résoudre.** Le projet comporte trois bases de données distinctes : une sur le poste de chaque étudiant, une sur le serveur de déploiement. Transmettre les modifications de schéma à la main garantit leur divergence — un `ALTER TABLE` oublié quelque part suffit. Flyway supprime ce risque en faisant des évolutions de schéma des fichiers versionnés dans Git, appliqués automatiquement et dans le même ordre sur chaque base.

Flyway applique les scripts de `src/main/resources/db/migration`, nommés `V<n>__<description>.sql` (deux underscores entre le numéro et la description). Une somme de contrôle est enregistrée pour chaque migration appliquée dans une table d'historique : **tout fichier déjà exécuté est immuable**, et toute évolution donne lieu à un nouveau fichier versionné. Cette règle garantit que le poste de développement, l'intégration continue et le serveur de production suivent exactement la même séquence de transformations.

Les données de référence — distributions, cas d'usage, applications — sont livrées par une migration dédiée : elles font partie intégrante du schéma et suivent le même cycle de vie.

### 5.5 Licence

**MIT.** Licence permissive, courte et largement comprise, elle autorise la réutilisation du code à des fins pédagogiques ou personnelles tout en préservant l'attribution. Une licence copyleft telle que la GPL-3.0 aurait imposé aux réutilisateurs de publier leurs propres travaux dérivés sous la même licence — une contrainte sans objet pour un projet dont la finalité est l'apprentissage et le partage.

**Composant tiers.** L'icône du manchot, dans le bandeau et l'onglet, vient de ProIcons, aussi sous licence MIT. Son copyright et le texte de sa licence sont publiés avec le site (`web/public/licences.txt`).

**Bas de page.** Le site affiche ses auteurs, le lien vers le code source et les licences, et la mention de la marque Linux demandée par la Linux Foundation. Il dit aussi ce qui est enregistré : les réponses, sans nom, compte, cookie ni adresse IP (RG-05), et le fait que le journal d'erreurs du serveur peut contenir une adresse IP. Ces informations sont réparties en trois colonnes titrées (Le projet, Vos données, Liens), empilées sous 760 px de large.

---

## 6. Modèle de données

### 6.1 Tables

| Table | Rôle |
|---|---|
| `distribution` | Distributions, exigences matérielles et attributs de profilage |
| `use_case` | Cas d'usage proposés par le questionnaire (table de référence) |
| `distribution_use_case` | Association N-N portant un poids de pertinence |
| `application` | Logiciels, Windows et Linux confondus |
| `application_alternative` | Auto-relation N-N : logiciel → équivalent Linux |
| `application_availability` | Disponibilité d'un logiciel sur une distribution donnée |
| `recommendation_session` | Historisation anonyme des recommandations |

### 6.2 Décisions de conception

**Valeurs numériques typées.** Toute donnée servant à un calcul est stockée dans un type entier, l'unité figurant dans le nom de la colonne (`min_ram_mb`, `min_storage_gb`, `min_cpu_mhz`). Un stockage textuel rendrait les comparaisons alphabétiques et donc fausses : `"512 Mo"` serait considéré comme supérieur à `"2 Go"`. Le formatage lisible relève de la couche d'interface.

**Absence de catalogue de composants.** Le projet ne comporte aucune table de processeurs, de cartes graphiques, de barrettes de mémoire ni de disques. Les caractéristiques nécessaires au calcul sont saisies directement dans le formulaire ou extraites du rapport DxDiag. Quatre motifs :

- **Seules les caractéristiques comptent.** La recommandation dépend de la fréquence, du nombre de cœurs, de la capacité mémoire et de l'architecture — jamais du modèle. Deux processeurs de marques différentes aux mêmes caractéristiques produisent exactement le même résultat.
- **Un catalogue de modèles vieillit immédiatement.** Il faudrait le tenir à jour à chaque génération de matériel, pour un bénéfice nul sur le classement. Le travail de documentation est mieux investi dans les distributions, où il est décisif.
- **L'utilisateur connaît rarement son modèle exact.** Il connaît en revanche sa quantité de mémoire, et DxDiag comme les paramètres système lui donnent la fréquence et le nombre de cœurs.
- **La carte graphique se réduit à une question binaire.** Ce qui discrimine les distributions n'est pas le modèle, mais la seule question : cette carte exige-t-elle un pilote propriétaire ? Une case à cocher suffit, et le critère correspondant (§2.3) ne lit rien d'autre.

Cette décision a remplacé une première conception comportant des tables `cpu` et `gpu` avec un score de référence par processeur. Ce score aurait dû être attribué à la main, sans source officielle mobilisable, pour un gain de précision nul : le filtre porte désormais sur la fréquence publiée, qui est une donnée constatable.

**Le poids est un attribut de relation.** `weight` qualifie le couple (distribution, cas d'usage) et non l'un des deux séparément : une distribution peut convenir remarquablement à la bureautique et médiocrement au jeu. Une donnée dépendant des deux extrémités d'une association appartient à la table d'association.

**Alternatives logicielles modélisées par auto-relation.** Le besoin relie un logiciel à un autre logiciel (Word → LibreOffice Writer), non un logiciel à une distribution.

**Disponibilité par distribution.** La table `application_availability` traite le cas, soulevé lors de la présentation intermédiaire, d'un logiciel ou d'un pilote disponible sous Linux mais pas sur toutes les distributions. Un booléen `available_on_linux` porté par l'application seule ne pouvait pas l'exprimer. Ces données sont en base pour les quatorze distributions, mais l'interface ne les affiche pas : un seul logiciel du catalogue est concerné, le pilote NVIDIA. L'écran indique seulement que son installation dépend de la distribution.

**Réponses du questionnaire en JSON.** La colonne `recommendation_session.answers` est de type `JSON`. Le questionnaire évoluera au fil des sprints ; figer chaque question en colonne imposerait une migration de schéma à chaque ajout, pour une donnée exploitée uniquement en analyse.

**Une session anonyme par construction (RG-05).** Une session contient un identifiant tiré au hasard, une date (UTC, à la seconde), les réponses du formulaire et la distribution classée première. Trois choix :

- **Une liste fermée de champs.** La route n'enregistre que les neuf réponses connues ; tout autre champ reçu est ignoré. Ajouter une question demande d'ajouter un champ dans le code, mais aucune migration.
- **Aucun texte libre.** Les cas d'usage sont les seules chaînes de caractères : seuls les codes présents dans `use_case` sont gardés.
- **Aucun lien entre deux sessions.** Ni compte, ni cookie, ni adresse IP : rien ne permet de rattacher deux recommandations à un même visiteur.

Une distribution inconnue est refusée (réponse 422) par le service et non par la seule clé étrangère : MongoDB n'en possède pas, et les deux bases doivent répondre de la même façon. Côté MongoDB, les sessions sont les documents de la collection `recommendation_sessions`.

**Codes et libellés distincts.** Les tables de référence portent un `code` stable, manipulé par le code Java, et un `label` affiché, susceptible d'évoluer. Comparer sur le libellé exposerait à une rupture silencieuse le jour d'une reformulation ; comparer sur l'identifiant technique produirait un code illisible et dépendant de l'ordre d'insertion.

**Colonnes nullables pour les exigences non publiées.** Lorsqu'un projet ne documente pas une exigence minimale, la colonne vaut `NULL` et le filtre correspondant est neutralisé (§2.3). Ces colonnes sont donc déclarées `Integer` et non `int` côté Java : un `int` aurait silencieusement converti l'absence de donnée en zéro.

**Vocation de légèreté : un fait, non une note.** La colonne `distribution.is_lightweight` (`BOOLEAN NOT NULL DEFAULT FALSE`, migration `V6__ajouter_is_lightweight.sql`) indique si le projet annonce lui-même viser le matériel modeste ou ancien. Le critère observable est défini dans la grille de codage (§5.6) et la citation officielle consignée au registre des attributions (§2). Trois choix :

- **Un booléen sur `distribution`, non un poids dans `distribution_use_case`.** La légèreté ne dépend que de la distribution, pas d'un couple avec un cas d'usage.
- **Non nullable, contrairement aux exigences matérielles.** Une exigence non publiée est une inconnue ; une vocation qui n'est annoncée nulle part est, par définition du critère, absente. `FALSE` est alors la valeur exacte et non un défaut par ignorance.
- **Jamais déduite de `min_ram_mb`.** Des exigences basses ne suffisent pas : les en déduire ferait compter le matériel deux fois (§2.3).

À ce stade, Xubuntu et antiX portent la valeur `TRUE`. Côté MongoDB, l'attribut est le champ `isLightweight` des documents de la collection `distributions`.

**Actions référentielles explicites.** `CASCADE` lorsque l'enfant n'a pas d'existence propre sans son parent, `RESTRICT` sur les tables de référence pour empêcher une suppression accidentelle, `SET NULL` sur l'historique afin qu'une session conserve sa valeur de trace même si la distribution est retirée du catalogue.

**Exception au typage des clés.** Les clés primaires sont des `BIGINT` (`Long` côté Java), à une exception près : `use_case.id` et la clé étrangère `distribution_use_case.use_case_id` sont des `INT` (`Integer` côté Java). Le commentaire en tête de `V1__init_schema.sql` annonce `BIGINT` pour toutes les clés ; une migration déjà appliquée ne se modifie pas, l'écart est donc consigné ici.

### 6.3 Constitution du catalogue

**Volumétrie visée** : une quinzaine de distributions documentées avec soin plutôt qu'une centaine renseignées approximativement. Vingt-et-une ont été relevées, quatorze sont retenues et en base depuis la migration `V11__ajouter_huit_distributions.sql` (US #181).

**Critère de sélection** : le catalogue doit couvrir l'ensemble des axes des grilles d'évaluation - toute l'étendue des niveaux de difficulté, les deux politiques de pilotes graphiques, des distributions très légères comme des distributions exigeantes, et au moins une cible explicite par cas d'usage, à l'exception de `OFFICE` (grille de codage, §4.2). Un catalogue composé uniquement de distributions grand public produirait des scores voisins et un moteur incapable de différencier les profils.

**Distributions retenues** (tâche #182) :

| Difficulté | Distribution | Ce qu'elle apporte au catalogue |
|---|---|---|
| 1 | Linux Mint | Accessible, pilote NVIDIA non fourni mais installable graphiquement |
| 1 | Ubuntu | Référence grand public, exigeante en mémoire (6 Go), pilote fourni |
| 1 | Ubuntu Studio | Cible explicite de `CREATIVE` |
| 1 | Zorin OS Education | Cible explicite de `EDUCATION` |
| 1 | Xubuntu | Légère, pilote fourni |
| 2 | MX Linux | Peu exigeante (1 Go), pilote non fourni |
| 2 | Bazzite | Cible explicite de `GAMING`, la plus exigeante (8 Go, 4 cœurs) |
| 2 | Manjaro | Dérivée d'Arch accessible, pilote fourni |
| 3 | Fedora Workstation | Cible explicite de `DEVELOPMENT` |
| 3 | antiX | Légère (512 Mo) et compatible 32 bits |
| 4 | CachyOS | Dérivée d'Arch optimisée, adaptée au jeu pour un utilisateur plus avancé que Bazzite, pilote fourni |
| 4 | Debian | Stabilité, choix du bureau à l'installation |
| 4 | Arch Linux | Publication continue, système composé par l'utilisateur |
| 5 | Gentoo | Seul niveau 5, compatible 32 bits |

Le catalogue couvre ainsi les cinq niveaux de difficulté, les deux politiques de pilotes (huit distributions fournissent le pilote NVIDIA, six non) et les machines 32 bits. Gentoo ne publie aucune exigence matérielle : elle passe donc le filtre de la phase 1 sur toute machine, sans empêcher pour autant l'avertissement RG-01 (§2.3). C'est sa difficulté qui l'écarte des profils débutants, sauf sur une machine 32 bits, où seules antiX et elle sont éligibles.

**Distributions écartées** :

- **Lubuntu et openSUSE Tumbleweed** : aucune exigence matérielle publiée, le filtre de la phase 1 ne pourrait rien en dire. Gentoo a la même limite, mais elle est la seule à représenter le niveau 5.
- **Pop!_OS, elementary OS et Zorin OS Core** : elles doublent Ubuntu ou Zorin OS Education sans l'emporter sur aucun axe (test de couverture, grille de codage §4.2).
- **openSUSE Leap** : avec ses notes, elle ne peut pas entrer dans les trois résultats. Dès qu'une machine l'accepte, au moins trois distributions font aussi bien ou mieux, en demandant moins de mémoire ou de fréquence : MX Linux, Xubuntu et Manjaro aux niveaux 1 et 2 ; MX Linux, Debian et antiX aux niveaux 3 à 5 (même test de couverture).
- **Debian sans bureau** : sans environnement graphique, elle ne répond pas au besoin d'un utilisateur de Windows.

**Sources admises** : les sites et documentations officiels des projets. Les comparatifs publiés par des tiers servent à repérer les distributions à examiner, non à justifier une note.

**Attribution des notes** : la difficulté et les poids de pertinence ne proviennent d'aucune source officielle et résultent d'un jugement. Les critères observables permettant de l'exercer de façon reproductible, le contrôle de cette reproductibilité par double codage d'un échantillon et le registre des attributions font l'objet du document `docs/grille-de-codage.md`.

---

## 7. Analyse de sécurité

### 7.1 Surface d'attaque

L'application n'expose ni compte utilisateur, ni authentification, ni donnée personnelle. **Ce choix est délibéré** : il supprime d'emblée les vulnérabilités les plus fréquentes et les plus lourdes à traiter correctement — gestion des mots de passe, des sessions, des jetons, des droits. Les entrées non fiables se limitent au formulaire et au rapport DxDiag collé.

**Consulter les sessions sans authentification (US-08).** Aucune route ne permet de lire les sessions enregistrées : sans authentification, elle serait publique. L'administrateur les lit par des requêtes SQL versionnées (`catalog-service/requetes/`), lancées dans le conteneur MySQL. Le contrôle d'accès est donc celui de la machine, par clé SSH, et l'application n'expose rien de plus. Trois limites sont assumées : la consultation demande un terminal ; seule la distribution classée première est connue, et non les trois proposées ; une session n'indique pas la version du moteur qui l'a produite. Les autres modes étudiés et le mode d'emploi figurent dans `docs/consulter-les-sessions.md`.

L'absence de publicité et de traçage écarte par ailleurs toute obligation de recueil du consentement et tout traitement de données à caractère personnel.

### 7.2 Risques identifiés et parades

La preuve de chaque parade (fichier, test ou mesure) figure dans `docs/securite.md`.

| Risque | Vecteur | Parade |
|---|---|---|
| Injection SQL | Paramètres d'API | Requêtes paramétrées via Spring Data ; aucune concaténation de chaîne dans une requête |
| Injection XSS | Affichage des saisies | React échappe par défaut ; usage de `dangerouslySetInnerHTML` **proscrit** |
| Valeurs d'entrée aberrantes | Formulaire | Contraintes `@Min` / `@Max` sur le contrat d'entrée, validées par `@Valid` avant tout traitement métier ; la validation du navigateur est un confort, celle du serveur la garantie |
| Déni de service par charge utile | DxDiag volumineux | Requête limitée à 64 Ko par nginx et par le service (réponse 413) ; extraction par expressions régulières bornées sur quelques champs ; texte brut ni stocké ni journalisé |
| Fuite de secrets | Identifiants en dépôt | Secrets en variables d'environnement et GitHub Secrets ; `.gitignore` couvrant les fichiers locaux |
| Requêtes inter-origines non maîtrisées | CORS | Origine du front autorisée nommément ; jamais `*` |
| Exposition de la base | Réseau | MySQL et MongoDB sans port publié vers l'hôte ; joignables uniquement depuis le réseau interne Docker |
| Élévation de privilèges en conteneur | Image Docker | Exécution sous utilisateur non privilégié ; image d'exécution minimale (JRE sur Alpine), sans JDK ni Maven |
| Dépendances vulnérables | Chaîne d'approvisionnement | Analyse des dépendances en intégration continue (`dependency-review` sur chaque pull request) |
| Divulgation par messages d'erreur | Réponses d'API | Gestionnaire d'exceptions global (`@RestControllerAdvice` étendant `ResponseEntityExceptionHandler`) ; réponses au format `ProblemDetail` (RFC 9457) ; aucune trace de pile renvoyée au client, le détail restant dans les journaux du serveur |
| Ports d'administration exposés | Spring Actuator | Seule la sonde `health` est publiée |

### 7.3 Limites reconnues

Jusqu'à la tâche #147, le fichier `docker-compose.yml` versionné contenait des mots de passe de base de données en clair, à titre de valeurs par défaut de développement (`devpassword`, `devroot`, `devmongo`). Ils ont été retirés : les deux fichiers Compose exigent désormais un fichier `.env` local, non versionné, et refusent de démarrer sans lui. Les anciennes valeurs restent lisibles dans l'historique Git : elles ne doivent plus être réutilisées. Le fichier de production, `docker-compose.prod.yml`, n'a jamais eu de valeur par défaut.

Le service est déployé sur une offre d'essai gratuite, sans haute disponibilité. La sauvegarde de la base est manuelle : la commande et la restauration, essayée en local, sont décrites dans le `README.md`. nginx limite chaque adresse IP à 10 requêtes par seconde vers l'API, avec une réserve de 100, puis répond 429 : cela ralentit un script, mais n'arrête pas une attaque menée depuis de nombreuses adresses. Le site est servi en HTTP, sans chiffrement : il a un nom de domaine (§9.3), mais pas de certificat, car l'enseignant a demandé de ne pas mettre HTTPS en place. Chaque recommandation ajoute une ligne à `recommendation_session`, sans purge automatique. La liste complète des limites et des améliorations possibles se trouve dans `docs/securite.md`.

---

## 8. Méthodologie et organisation

### 8.1 Cadre de travail

Sprints d'une semaine, du jeudi au mercredi, suivis dans **Taiga** : https://tree.taiga.io/project/martinbuchet-linuxrecommendation. Chaque user story est une *story* du backlog : estimée en points, rattachée à un epic et à un sprint, puis découpée en tâches. Les *issues* Taiga sont réservées aux anomalies et aux questions, hors backlog. Une revue en fin de sprint dresse l'état d'avancement et réajuste le périmètre restant. Les conventions de l'équipe (définitions de prêt et de terminé, cérémonies, vélocité) figurent dans le wiki du projet.

### 8.2 Règles de contribution

- Une branche par fonctionnalité : `feat/moteur-scoring`, `fix/parsing-dxdiag`.
- **Commits conventionnels** (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `ci:`, `chore:`) — exigés par release-please, qui en déduit le numéro de version et le journal des modifications. Cette convention est suivie systématiquement depuis la mi-novembre 2026. Dix-huit commits antérieurs ne la respectent pas ; l'historique partagé n'a pas été réécrit.
- Toute fusion vers `main` passe par une *pull request* relue par l'autre membre. Même à deux, la revue croisée détecte des erreurs et matérialise le travail d'équipe, l'un des objectifs du cours.
- La branche `main` est protégée (ruleset GitHub) : pull request et approbation de l'autre membre obligatoires, suppression et force-push bloqués. La réussite de l'intégration continue est exigée par le ruleset : une pull request ne peut être fusionnée que si les jobs `test-recommendation`, `test-catalog` et `build-web` sont verts.
- Les commits s'étalent du 15 octobre 2026 à la remise, avec une forte concentration en décembre : environ les deux tiers datent du 10 décembre ou après.
- Un fichier `.gitattributes` normalise les fins de ligne en LF dans le dépôt. Les deux postes de travail étant sous Windows, son absence produisait des différences fantômes sur des fichiers non modifiés.

Le détail pratique — vocabulaire, commandes, format des messages, mécanisme des releases — figure en annexe B.

### 8.3 Répartition

Le plan de départ découpait le travail **par service**. En pratique, chacun a travaillé sur les deux services, l'interface, les données et le déploiement : les tâches ont été réparties story par story dans Taiga. Le tableau donne les principales contributions de chacun.

| Domaine | Mücahit | Martin |
| --- | --- | --- |
| `catalog-service` | Ports et domaine, adaptateurs JPA, DTO et gestion des erreurs, historisation | Adaptateurs MongoDB, tests sur de vraies bases, logiciels et alternatives |
| `recommendation-service` | Première version du moteur, critère de légèreté, lecture du rapport DxDiag, analyse de sensibilité | Indicateur RG-01, motifs en langage non technique, départage des égalités, couverture de tests |
| Interface web | Première version, écran et tutoriel DxDiag, accessibilité | Contrôle des saisies, fiche d'une distribution, écran des alternatives, mise en forme |
| Données du catalogue | Schéma initial, passage à 14 distributions | Exigences matérielles, catalogue de logiciels, corrections de notes |
| CI et déploiement | Conteneurs des deux services, pile de production, revue de sécurité | Chaîne de CI, release-please, déploiement automatique, sauvegarde |

Le travail de documentation du catalogue (§6.3) suit une méthode à part : il est réparti pour le relevé des faits, **codé ensemble, puis contrôlé par un double codage séparé sur un échantillon**, selon la méthode décrite dans la grille de codage.

Chacun relit systématiquement le travail de l'autre : **les deux** membres doivent savoir défendre l'intégralité du projet à l'oral.

---

## 9. Déploiement et intégration continue

### 9.1 Chaîne d'intégration

```
Push / PR ──► compilation Maven
          ──► tests unitaires et tests d'intégration des adaptateurs JPA et MongoDB (MySQL et MongoDB réels, Testcontainers)
          ──► tests (Vitest) et build npm du front
          ──► construction des images Docker
          ──► release-please : pull request de publication, puis tag et release GitHub par service
          ──► publication sur Docker Hub de l'image du service publié
          ──► déploiement du service publié sur la VM (SSH, commande forcée)
```

### 9.2 Images publiées

| Image | Contenu |
|---|---|
| `<compte>/linux-reco-catalog` | catalog-service |
| `<compte>/linux-reco-recommendation` | recommendation-service |
| `<compte>/linux-reco-web` | Interface React servie par nginx |

Chaque image porte le numéro de version de son service, issu de release-please, l'empreinte du commit et l'étiquette `latest`. L'exigence de deux images versionnées est ainsi dépassée.

**Chaîne de publication.** Les images sont publiées sur Docker Hub, sous le compte du projet. Le workflow `release-please.yml` appelle `publish.yml` pour chaque service dont une release vient d'être créée. Un tag posé par release-please ne peut pas déclencher lui-même un autre workflow (restriction de GitHub sur le jeton `GITHUB_TOKEN`), d'où cet appel direct. Avant toute publication, `release-please.yml` lance une seule fois `ci.yml` (tests des deux services Java et construction du front) : un échec bloque toutes les publications et le déploiement. Le job de tests de `publish.yml` ne sert plus qu'aux pull requests et aux publications manuelles. L'authentification utilise un jeton d'accès Docker Hub limité à la lecture et à l'écriture, transmis explicitement au seul workflow qui en a besoin ; le nom du compte, public, est une variable de dépôt. Chaque service suit sa propre version, et la pile de production fixe une variable par image (`CATALOG_VERSION`, `RECOMMENDATION_VERSION`, `WEB_VERSION`). Une publication manuelle reste possible depuis l'onglet *Actions* (`workflow_dispatch`), à lancer depuis le tag de la release pour que l'image corresponde au code de la version. NF-08 est satisfait : chaque version déployée correspond à une release GitHub et à une image portant le même numéro.

**Dépendances en cache.** Maven Central limite le nombre de requêtes par adresse IP (réponse 429), et les machines de GitHub partagent les leurs. Une release ne doit donc rien retélécharger inutilement. release-please modifie la version du projet dans `pom.xml`, ce qui invalidait la couche Docker des dépendances à chaque release. Une étape préparatoire du `Dockerfile` des deux services Java fixe donc cette version à `0.0.0` avant le téléchargement ; le vrai `pom.xml` n'est copié qu'ensuite, et le `.jar` garde sa vraie version. La couche est refaite si le `pom.xml` change ailleurs, si l'image Maven change, ou si GitHub a supprimé le cache (7 jours sans lecture). L'analyse des dépendances (`submit-maven`) a son propre cache, car son plugin ne figure pas dans celui des tests.

**Historique.** Jusqu'à la version 2.6 de ce document, les images étaient publiées sur GitHub Container Registry, sous `ghcr.io/kerngezonddenker`. La release `catalog-service-v0.2.0`, antérieure à la chaîne de publication, n'a pas d'image.

### 9.3 Hébergement

Déploiement par `docker-compose` sur une machine virtuelle Google Cloud, avec une offre d'essai gratuite, donc limitée dans le temps.

**Mise en ligne.** Une version minimale était prévue au sprint 4 (19/11 → 25/11), pour ne pas repousser le déploiement en fin de projet : c'est la principale cause d'échec du critère AA n°3. Elle est en ligne depuis le 10 décembre 2026, plus tard que prévu, mais avant la fin du développement. Le livrable est une URL publique répondant sur `/actuator/health`.

**Déploiement continu.** Après la publication d'une image, le workflow `release-please.yml` se connecte en SSH à la VM et met à jour le seul service publié : l'image est téléchargée, la version écrite dans `.env` et le conteneur recréé. Deux routes sont ensuite contrôlées : `/actuator/health` pour `recommendation-service`, et `/api/v1/use-cases` pour `catalog-service` et MySQL. Un échec rend le job rouge. La version en ligne suit ainsi les releases sans intervention, et chaque déploiement laisse une trace dans l'onglet *Actions* (NF-08).

La clé SSH utilisée est dédiée à la CI. Dans `authorized_keys`, elle est limitée par `restrict,command=` au script `deploiement/deployer-linuxreco.sh` : elle ne peut lancer que « service version », avec une liste blanche de services et une version contrôlée au format `x.y.z` avant toute modification de fichier, ce qui ferme la porte à une injection de commande. La clé d'hôte de la VM est fixée dans la CI, et le secret n'est lisible que depuis l'environment GitHub `production`, limité à la branche `main`. Aucune approbation supplémentaire n'est exigée : la fusion de la pull request de release est déjà une décision relue par l'autre membre.

**Nom de domaine.** Le site est accessible à l'adresse `http://linux-recommendation.duckdns.org/`. Ce nom est fourni par Duck DNS, un service gratuit qui associe un sous-domaine de `duckdns.org` à l'adresse IP publique de la VM. Le visiteur n'a donc pas à retenir une adresse IP. Celle-ci est statique : l'association a été enregistrée une fois et n'a pas besoin d'être mise à jour. Le service a été retenu pour sa gratuité, sans comparaison préalable avec d'autres. La gestion d'un nom de domaine dépasse le cadre du cours : ce nom est un confort d'accès, pas une exigence du projet.

Duck DNS ne fait que traduire le nom en adresse : le navigateur contacte ensuite directement la VM, sur le port 80. Le code n'a pas changé : nginx accepte n'importe quel nom d'hôte (`server_name _`) et l'interface appelle l'API par des chemins relatifs. La CI, elle, se connecte à la VM par son adresse IP et ne dépend pas de ce nom. Si Duck DNS tombe en panne, le site reste joignable par l'adresse IP de la VM.

**Limite reconnue.** Le port 22 de la VM reste ouvert à Internet, comme pour l'administration manuelle, et l'utilisateur de déploiement dispose de `sudo` : la commande forcée en est la seule borne. Un accès par Identity-Aware Proxy de Google Cloud fermerait le port 22 au public ; il est écarté au regard du temps restant. La discussion figure dans `docs/securite.md`.

---

## 10. Plan d'implémentation

Sprints d'une semaine, du jeudi au mercredi, jusqu'au sprint 9, puis plus courts ou décalés pour suivre la remise et l'oral : du 29/10/2026 au 07/01/2027. Le détail des stories de chaque sprint est tenu dans Taiga (§8.1).

| Sprint | Dates | Contenu | Livrable vérifiable |
|---|---|---|---|
| **1** | 29/10 → 04/11 | Cahier des charges, note technique, schéma commenté | Documents en dépôt |
| **2** | 05/11 → 11/11 | Grille de codage, gabarit du registre des attributions | Grille en dépôt |
| **3** | 12/11 → 18/11 | Dépôt et squelettes, `catalog-service` en ports et adaptateurs, chaîne CI, moteur de scoring et **tests unitaires**, indicateur RG-01, données de référence | CI verte sur chaque PR, moteur couvert par les tests |
| **4** | 19/11 → 25/11 | Adaptateur JPA testé sur un vrai MySQL ; **mise en ligne** | URL publique répondant sur `/actuator/health` |
| **5** | 26/11 → 02/12 | API REST du catalogue, release-please et images versionnées, relevé des faits du catalogue, endpoint de recommandation | Recommandation calculée de bout en bout |
| **6** | 03/12 → 09/12 | Codage du catalogue, saisie matérielle, questionnaire, écran de résultats | Parcours utilisateur complet, registre des attributions complété |
| **7** | 10/12 → 16/12 | Restitution motivée et fiche de distribution, **adaptateur MongoDB** | Motifs affichés en langage non technique |
| **8** | 17/12 → 23/12 | Bascule de base, revue de sécurité, double codage de contrôle (grille de codage §5.3), **analyse de sensibilité** | Démonstration de la bascule, `docs/securite.md`, taux d'accord publié, robustesse du classement mesurée |
| **9** | 24/12 → 30/12 | Audit d'accessibilité | Parcours complet au clavier |
| **10** | 31/12 → 03/01 | Gel du code, finalisation documentaire | **Dossier remis le 03/01** |
| **11** | 03/01 → 07/01 | Préparation de l'oral, puis défense | Répétition croisée, **oral le 07/01** |

Ce tableau est le plan établi au départ. La mise en ligne, prévue au sprint 4, a eu lieu le 10/12, au sprint 7 (§9.3).

**Variables d'ajustement** en cas de retard, dans cet ordre de sacrifice : alternatives logicielles (F6), parsing DxDiag (F2), historisation (F7). L'adaptateur MongoDB et les tests unitaires ne sont **jamais** sacrifiables : ils répondent directement à la grille (AA n°2) et à l'énoncé (test unitaire).

Ces fonctionnalités sacrifiables (F2, F6, F7) n'étaient rattachées à aucun sprint au départ. Aucune n'a été sacrifiée : les trois ont été réalisées au sprint 8.

---

## 11. Développements futurs

Pistes identifiées mais délibérément écartées du périmètre :

- Externalisation des coefficients du moteur dans un fichier de configuration, afin de les modifier sans recompilation
- Échelle à trois niveaux pour la politique de pilotes graphiques, en remplacement du booléen actuel (voir §2.3)
- Passage de l'interface à TypeScript
- Comptes utilisateurs et historique personnel de recommandations
- Détection matérielle automatisée sous Linux pour les utilisateurs déjà migrés
- Pondérations ajustées statistiquement à partir des sessions historisées
- Internationalisation (français / néerlandais / anglais), facilitée par la séparation `code` / `label`
- Prise en compte de l'intention d'apprentissage, distincte du niveau déclaré : une question agissant sur la difficulté visée permettrait d'orienter vers une distribution plus exigeante un utilisateur souhaitant progresser (voir la limite assumée en §4.2 de la grille de codage)
- Passerelle d'API en frontal des deux services
- Intégration de Lubuntu et d'openSUSE Tumbleweed si leurs projets publient des exigences matérielles (§6.3)

---

## 12. Traçabilité avec la grille d'évaluation

Les critères sont ceux de la grille d'évaluation de l'unité d'enseignement. La dernière colonne indique le fichier à ouvrir ou la démonstration à faire pour le vérifier.

**Seuil de réussite**

| Acquis | Critère de la grille | Traité en | Preuve |
|---|---|---|---|
| AA n°1 | Produire son propre cahier des charges | Ce document | Tableau des versions, en tête de ce document |
| AA n°1 | Défendre ses choix techniques, base de données comprise | §5 | Tableau du §5.1 : solution retenue, alternatives et motif |
| AA n°1 | Développer la solution en architecture micro-services | §4.2 | `catalog-service/` et `recommendation-service/`, chacun avec son `Dockerfile` et sa version ; appel HTTP dans `CatalogClient.java` |
| AA n°2 | Faire fonctionner l'architecture en environnement multi-tiers et micro-services | §4.1, §9 | `docker-compose.yml` : interface, services et bases dans des conteneurs séparés ; démonstration par le `README.md`, « Démarrage » |
| AA n°2 | Base de données changeable sans impact sur l'application | §5.3 | Démonstration `docs/demo-bascule.md` ; `ContratAdaptateursCatalogue.java`, joué sur MySQL et sur MongoDB ; `ArchitectureHexagonaleTest.java` ; intégrité des données : clés étrangères et contraintes `CHECK` de `V1__init_schema.sql` |
| AA n°3 | Transférer les développements sur un serveur central | §9.3 | `docker-compose.prod.yml`, `deploiement/deployer-linuxreco.sh`, job `deployer` de `release-please.yml` ; procédure dans le `README.md`, « Mise en ligne » |
| AA n°3 | Montrer que l'application fonctionne | §9.3 | Démonstration sur `http://linux-recommendation.duckdns.org/` ; sonde `/actuator/health` ; `docs/mesures/nf-01.md`, mesuré sur le serveur |

**Degré de maîtrise**

| Critère de la grille | Traité en | Preuve |
|---|---|---|
| Techniques de programmation | §5.3, §4.3 | `ScoringEngine.java` et `ScoringEngineTest.java` ; ports dans `domain/port/`, adaptateurs dans `persistence/jpa/` et `persistence/mongo/` |
| Pertinence des commentaires | §5.4 | Migrations de `db/migration/`, `docker-compose.yml` et `web/nginx.conf` : les commentaires y expliquent les choix |
| Qualité des documents produits | Ce document | `README.md` et `docs/`, dont la liste figure dans le `README.md`, « Documentation » |
| Lisibilité du code | §5.3, §8.2 | Paquetages `domain/`, `application/` et `infrastructure/` de `catalog-service` ; règles de relecture de `CONTRIBUTING.md` (§5) |
| Respect des normes en vigueur | §3 (NF-04), §5.2, §8.2 | HTML sémantique et accessibilité, audités dans `docs/mesures/nf-04.md` ; feuille de styles `web/src/index.css` ; erreurs au format RFC 9457 dans `GestionnaireErreurs.java` ; commits conventionnels |
| Degré d'autonomie | §2.3, §6.2, §6.3, §8.3 | `docs/registre-des-attributions.md` : notes sourcées ; `docs/grille-de-codage.md` (§5.3) : double codage ; `docs/mesures/nf-06.md` et `docs/securite.md` : limites mesurées et reconnues |

---

## 13. Sources

Documentation officielle consultée pour l'établissement des choix techniques de ce document.

**Couche applicative**

- Spring Boot — documentation de référence : `https://docs.spring.io/spring-boot/`
- Spring Boot Actuator, points d'accès de supervision : `https://docs.spring.io/spring-boot/reference/actuator/endpoints.html`
- JUnit 6, guide de l'utilisateur : `https://docs.junit.org/`

**Couche d'interface**

- React, documentation officielle : `https://react.dev/`
- Vite, guide de démarrage : `https://vite.dev/guide/`
- HTML sémantique et accessibilité, MDN Web Docs : `https://developer.mozilla.org/fr/docs/Web/HTML`

**Base de données**

- MySQL 8.4 Reference Manual : `https://dev.mysql.com/doc/refman/8.4/en/`
  - Types entiers : `integer-types.html`
  - Types `CHAR`, `VARCHAR` et `TEXT` : `char.html`
  - Contraintes `CHECK` : `create-table-check-constraints.html`
  - Sensibilité à la casse des identifiants : `identifier-case-sensitivity.html`
  - Contraintes de clés étrangères et actions référentielles : `create-table-foreign-keys.html`
- MongoDB Manual : `https://www.mongodb.com/docs/manual/`
- Flyway, documentation Redgate : `https://documentation.red-gate.com/flyway`

**Architecture**

- Alistair Cockburn, *Hexagonal Architecture (Ports and Adapters)* : `https://alistair.cockburn.us/hexagonal-architecture/`
- Martin Fowler, *Microservices* : `https://martinfowler.com/articles/microservices.html`

**Déploiement, intégration continue et versionnage**

- Docker, documentation officielle : `https://docs.docker.com/`
- GitHub Actions : `https://docs.github.com/en/actions`
- release-please : `https://github.com/googleapis/release-please`
- release-please-action : `https://github.com/googleapis/release-please-action`
- Conventional Commits, spécification 1.0.0 : `https://www.conventionalcommits.org/fr/v1.0.0/`
- Semantic Versioning : `https://semver.org/lang/fr/`
- Duck DNS, présentation du service : `https://www.duckdns.org/about.jsp`

**Sécurité et licence**

- OWASP Top Ten : `https://owasp.org/www-project-top-ten/`
- Licence MIT, texte de référence : `https://opensource.org/license/mit`

**Git**

- Pro Git, Scott Chacon et Ben Straub (ouvrage libre, version française) : `https://git-scm.com/book/fr/v2`
- Documentation GitHub : `https://docs.github.com/fr`

Les sources du catalogue de distributions — sites et documentations officiels des projets retenus — sont consignées individuellement dans `docs/registre-des-attributions.md`.

---

## Annexe A — Glossaire

| Terme | Définition |
|---|---|
| **Distribution** | Système d'exploitation complet bâti sur le noyau Linux |
| **Environnement de bureau** | Interface graphique (GNOME, KDE, XFCE…) déterminant l'apparence et la consommation de ressources |
| **Pilote propriétaire** | Pilote à code fermé, ici principalement celui de NVIDIA, que toutes les distributions n'intègrent pas |
| **DxDiag** | Outil de diagnostic Windows produisant un rapport matériel textuel |
| **Port / adaptateur** | Interface définie par le domaine (port) et son implémentation technique interchangeable (adaptateur) |
| **Migration** | Script de transformation du schéma, versionné et appliqué une seule fois |
| **Sans état** *(stateless)* | Se dit d'un service qui ne conserve rien en mémoire entre deux requêtes |
| **Actuator** | Module Spring Boot exposant des routes de supervision, dont `/actuator/health` |
| **Coder** *(au sens de l'analyse de données)* | Attribuer à un cas observé la valeur correspondante d'une grille d'évaluation ; sans rapport avec l'écriture de programmes |
| **Normalisation min-max** | Ramener une valeur sur une échelle donnée par `(valeur − minimum) / (maximum − minimum) × amplitude` |

---

## Annexe B — Prise en main de Git et GitHub

Aucun membre de l'équipe n'avait utilisé Git auparavant. Cette annexe fixe le vocabulaire et le flux de travail retenus.

### B.1 Git n'est pas GitHub

**Git** est un logiciel installé sur votre machine. Il enregistre l'historique complet des modifications de votre projet et fonctionne sans connexion réseau.

**GitHub** est un site qui héberge une copie de cet historique en ligne et ajoute des outils de collaboration : revue de code, suivi des tâches, automatisation.

On peut utiliser Git seul. On ne peut pas utiliser GitHub sans Git.

### B.2 Vocabulaire

| Terme | Définition |
|---|---|
| **Dépôt** *(repository)* | Le projet, avec la totalité de son historique |
| **Commit** | Un instantané de l'état complet du projet à un moment donné, accompagné d'un message |
| **Branche** | Une ligne d'historique parallèle, permettant de travailler sans perturber `main` |
| **`main`** | La branche principale, qui doit toujours être fonctionnelle |
| **Push** | Envoyer ses commits locaux vers GitHub |
| **Pull** | Récupérer les commits déposés par l'autre membre |
| **Pull request (PR)** | Demande de fusion d'une branche vers `main`, soumise à relecture |
| **Merge** | Intégration effective d'une branche dans une autre |
| **Tag** | Étiquette posée sur un commit précis, par exemple `v1.2.0` |
| **Release** | Publication GitHub associée à un tag, accompagnée de son journal des modifications |

### B.3 Configuration initiale

```bash
git config --global user.name "Prénom Nom"
git config --global user.email "adresse@exemple.be"
```

L'adresse doit être celle du compte GitHub, faute de quoi les commits ne vous seront pas attribués.

### B.4 Cycle de travail quotidien

```bash
# 1. Partir d'un main à jour
git checkout main
git pull

# 2. Créer une branche pour la tâche en cours
git checkout -b feat/moteur-scoring

# 3. Travailler, puis enregistrer par étapes cohérentes
git add chemin/du/fichier
git commit -m "feat(reco): calcul du score d'adequation a l'usage"

# 4. Publier la branche sur GitHub
git push -u origin feat/moteur-scoring

# 5. Ouvrir une pull request, la faire relire, puis la fusionner
```

**Ajouter les fichiers un par un.** `git add .` ajoute tout ce qui a changé dans le dossier, y compris un fichier local ajouté par accident. Nommer chaque fichier oblige à vérifier ce que l'on enregistre (voir aussi `CONTRIBUTING.md`).

**Un commit par unité de sens.** Un commit qui modifie le moteur, corrige une faute dans le README et change la configuration Docker est impossible à relire et impossible à annuler proprement.

**Ne jamais travailler directement sur `main`.** La branche est protégée : toute modification y arrive par une pull request relue.

### B.5 Messages de commit

Le format **Conventional Commits** est obligatoire : il conditionne le fonctionnement de release-please.

```
<type>(<portée facultative>): <description à l'impératif>
```

| Type | Usage | Effet sur la version |
|---|---|---|
| `feat` | Nouvelle fonctionnalité | Incrémente le chiffre du milieu (1.2.0 → 1.3.0) |
| `fix` | Correction d'anomalie | Incrémente le dernier chiffre (1.2.0 → 1.2.1) |
| `docs` | Documentation seule | Aucun, sauf si le commit touche un service Java : il incrémente alors le dernier chiffre |
| `test` | Ajout ou modification de tests | Aucun |
| `refactor` | Réorganisation sans changement de comportement | Aucun |
| `chore` | Tâche d'intendance (dépendances, configuration) | Aucun |
| `ci` | Intégration continue | Aucun |
| `feat!` ou `fix!` | Changement incompatible | Incrémente le premier chiffre (1.2.0 → 2.0.0) |

### B.6 Releases et images Docker

1. Vous fusionnez des pull requests dans `main` avec des messages conventionnels.
2. **release-please** lit l'historique, en déduit le numéro de version suivant, et ouvre une *pull request de publication* contenant le journal des modifications généré.
3. Vous relisez cette pull request et la fusionnez quand vous jugez la version prête.
4. release-please pose alors le tag et crée la release GitHub.
5. Dans la foulée, le même workflow lance une seule fois les tests et la construction du front ; s'ils réussissent, il construit l'image Docker de chaque service publié et la pousse sur le registre d'images avec ce numéro de version.
6. Enfin, le même workflow déploie la nouvelle version de ce service sur la VM, sans intervention manuelle.

Vous ne calculez donc pas les numéros de version à la main : ils découlent de vos messages de commit. Seule exception, la version 1.0.0 : elle marque la version remise, et a été demandée par la ligne `Release-As: 1.0.0` à la fin d'un message de commit (#256).

### B.7 Fichiers à ne jamais committer

Un `.gitignore` est placé à la racine. Il exclut notamment :

```
target/
node_modules/
dist/
*.local
.env
.env.*
application-local.yml
.idea/
.vscode/settings.json
*.iml
```

Un fichier propre à un seul poste (par exemple un `docker-compose.override.yml` de contournement) ne va pas dans le `.gitignore`, qui est partagé, mais dans `.git/info/exclude` : ce fichier suit les mêmes règles et n'est jamais committé.

**Un secret committé est un secret compromis, définitivement** : même supprimé par la suite, il reste consultable dans l'historique. Identifiants de base de données et jetons Docker Hub passent exclusivement par les variables d'environnement et les GitHub Secrets.