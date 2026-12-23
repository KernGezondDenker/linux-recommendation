# Registre des attributions

Transcription dans le dépôt du relevé `releve-des-distributions.xlsx`.
Vingt-et-une distributions ont été examinées ; six sont retenues pour
la première version, dont Xubuntu, ajoutée par l'US #170 pour sa
vocation de légèreté.

**Chaîne de justification** — rappel de `grille-de-codage.md` :

```
fait observé  →  source qui l'atteste  →  critère de la grille  →  note
```

La source atteste le **fait**, jamais la note : aucune documentation ne
déclare un « niveau de difficulté ».

---

## 1. Exigences matérielles

Valeurs converties en entiers, unité dans le nom de la colonne.
`NULL` signifie **non publiée par l'éditeur**. Les témoignages de
forums donnent parfois des chiffres, mais ils varient d'un cas à
l'autre et dépendent de la machine de chacun : ce ne sont pas des
exigences publiées, et ils ne sont donc pas retenus.

| Distribution | `min_ram_mb` | `recommended_ram_mb` | `min_storage_gb` | `recommended_storage_gb` | `min_cpu_mhz` | `min_cpu_cores` |
|---|---|---|---|---|---|---|
| Linux Mint 22.3 | 2048 | NULL | 20 | NULL | NULL | NULL |
| Ubuntu Studio 26.04.1 | 4096 | 16384 | 32 | 64 | NULL | NULL |
| Fedora Workstation 45 | 4096 | 8192 | 15 | 20 | 2000 | 2 |
| CachyOS 261123 | 3072 | 8192 | 30 | 50 | NULL | NULL |
| Zorin OS Education 18.2 | 2048 | NULL | 35 | NULL | 1000 ⚠ | 2 |
| Xubuntu 26.04.1 | 1024 | 2048 | 9 | 20 | NULL | NULL |

**Sources**

| Distribution | URL |
|---|---|
| Linux Mint | `https://blog.linuxmint.com/?p=4981` |
| Ubuntu Studio | `https://ubuntustudio.org/download/` |
| Fedora Workstation | `https://docs.fedoraproject.org/en-US/release-notes/f45/` |
| CachyOS | `https://wiki.cachyos.org/installation/installation_prepare/` |
| Zorin OS | `https://help.zorin.com/docs/getting-started/system-requirements/` |
| Zorin OS Education | `https://zorin.com/os/download/18/education/` |
| Xubuntu | `https://xubuntu.org/download/` |

**Observations notables**

- **Fedora Workstation publie bien une RAM minimale.** Le registre
  affirmait le contraire. Les notes de version de Fedora 45 publient un
  minimum (2 GHz double cœur, 4 Go, 15 Go) et une configuration
  recommandée (8 Go, 20 Go) : `V5__corriger_exigences_materielles.sql`
  corrige la base. `min_ram_mb` reste nullable pour les éditeurs qui ne
  publient pas de minimum.
- **Linux Mint ne publie plus de configuration recommandée** pour la
  22.3 (les 4 Go et 100 Go ont disparu des pages officielles) : NULL
  depuis V5.
- Deux publient un nombre de cœurs minimal : Fedora Workstation et
  Zorin OS Education (2 chacune). Ubuntu Studio annonce « Intel Core 2
  Duo equivalent », sans fréquence ni nombre de cœurs : la valeur 2 de
  V2 était une déduction, ramenée à NULL par V5.
- **Xubuntu publie un stockage minimum de 8,6 Go**, arrondi à 9
  (entier supérieur). Les 1,5 GHz double cœur qu'elle annonce sont une
  configuration recommandée, pas minimale : `min_cpu_mhz` reste NULL.
- **Aucune des six ne publie de score de référence processeur.** Toutes
  annoncent une fréquence, quand elles annoncent quelque chose. La
  colonne `min_cpu_score` a donc été remplacée par `min_cpu_mhz`.

**⚠ À confirmer avant présentation**

- `min_cpu_mhz` de Zorin OS Education : la valeur 1000 est reprise de la
  page de prérequis de l'édition **Core**. La page de l'édition
  Education ne la répète pas. Vérifier qu'elle s'applique bien, ou
  passer la valeur à `NULL`.
- Même question pour `ships_proprietary_drivers` de l'édition Education,
  hérité de l'édition Core.
- Le relevé portait `2000` pour la RAM de Zorin Education et `2GB`
  ailleurs. 2 Go valent 2048 Mo : la valeur a été harmonisée à 2048.
  Conversion à relire.

---

## 2. Politique de pilotes et architecture

| Distribution | `ships_proprietary_drivers` | Fait observé | `supports_32bit` |
|---|---|---|---|
| Linux Mint | **FALSE** | « Proprietary drivers such as the ATI or Nvidia drivers are easy to install but **not installed by default** » | FALSE (abandonné après la version 20) |
| Ubuntu Studio | TRUE | Fournis | FALSE |
| Fedora Workstation | **FALSE** ⚠ | Voir ci-dessous | FALSE |
| CachyOS | TRUE | Proposés à l'installation | FALSE |
| Zorin OS Education | TRUE ⚠ | Hérité de l'édition Core | FALSE |
| Xubuntu | TRUE | Nouvel installateur Ubuntu : option « logiciels tiers » ([source](https://lists.snapcraft.io/archives/technical-board/2025-May/003016.html)) | FALSE |

**⚠ Contradiction résolue — Fedora Workstation.** Le relevé portait
`yes` dans la ligne matérielle, alors que la ligne de difficulté du même
relevé énumère « Enable RPM Fusion Repositories » et « Install NVIDIA
Drivers (If Applicable) » parmi les étapes post-installation.

Les deux affirmations sont incompatibles : si l'activation d'un dépôt
tiers est nécessaire pour obtenir le pilote, alors la distribution ne le
fournit pas. La valeur retenue est donc **FALSE**, et c'est la ligne de
difficulté qui fait foi puisqu'elle décrit une action concrète.

**Limite du booléen.** `ships_proprietary_drivers` ne distingue pas
Linux Mint, dont le gestionnaire de pilotes est graphique et
immédiatement accessible, de Fedora, qui exige l'activation d'un dépôt
tiers. Les deux valent `FALSE`, conformément à la règle de la grille de
codage (§5.5). Cette nuance est portée par la colonne `install_method`
de `application_availability` (§5), qui décrit *comment* obtenir le
pilote sur chaque distribution.

**Vocation de légèreté (`is_lightweight`).** Fait relevé, et non codé,
selon la règle de la grille de codage (§5.6) : le projet annonce
lui-même viser le matériel modeste ou ancien.

| Distribution | `is_lightweight` | Fait observé | Source |
|---|---|---|---|
| Xubuntu | **TRUE** | « lightweight enough to run on moderately old machines » | https://xubuntu.org/ |
| Linux Mint, Ubuntu Studio, Fedora Workstation, CachyOS, Zorin OS Education | FALSE | Aucune vocation de légèreté annoncée | Pages officielles du §1 |

MX Linux, candidate relevée, reste à FALSE faute de page officielle
consultée (site inaccessible lors du relevé). Elle sera réexaminée avec
l'intégration des distributions supplémentaires (US #181).

---

## 3. Niveau de difficulté

| Distribution | Note | Critère déclenchant (repris de la grille) | Fait observé | Source |
|---|---|---|---|---|
| Linux Mint | 1 | Installation entièrement graphique ; aucune commande nécessaire pour un usage courant | Tout est en interface graphique, système prêt à l'emploi | Guide d'installation officiel |
| Ubuntu Studio | 1 | Installation entièrement graphique, sans choix technique ; pilotes détectés et proposés automatiquement ; aucune commande nécessaire pour un usage courant | Installateur Ubuntu graphique (option logiciels tiers) ; outil graphique « Ubuntu Studio Installer » pour ajouter des flux de travail | `https://ubuntustudio.org/download/` |
| Fedora Workstation | 3 | Configuration post-installation attendue (dépôts tiers, codecs, pilotes) | Pilote NVIDIA et codecs multimédias complets dans des dépôts tiers (RPM Fusion) à activer après l'installation | `https://docs.fedoraproject.org/en-US/workstation-working-group/third-party-repos/` |
| CachyOS | 3 | Configuration post-installation attendue, en ligne de commande | Liste d'étapes post-installation documentée par le projet | `https://wiki.cachyos.org/configuration/post_install_setup/` |
| Zorin OS Education | 1 | Installation entièrement graphique ; aucune commande nécessaire | ⚠ **manquant** | `https://help.zorin.com/docs/getting-started/install-zorin-os/` |
| Xubuntu | 1 | Installation entièrement graphique, sans choix technique ; pilotes détectés et proposés automatiquement ; aucune commande nécessaire pour un usage courant | Nouvel installateur Ubuntu, graphique, avec option « logiciels tiers » (pilotes, codecs) ; logithèque, mises à jour et pilotes additionnels en interface graphique | `https://docs.xubuntu.org/user/C/installation.html` ; `https://docs.xubuntu.org/user/C/software-management.html` |

**⚠ Trois corrections à faire**

1. **Ubuntu Studio — résolu le 11/12/2026.** « La richesse du
   préinstallé peut désorienter » n'étant pas un critère de la grille
   (§3), la distribution a été recodée sur les critères existants :
   niveau 1. `V5__corriger_exigences_materielles.sql` corrige la base.
2. **Fedora Workstation, résolu le 19/12/2026.** Les sources
   `techhut.tv` et une vidéo sont remplacées par la documentation
   officielle de Fedora sur les dépôts tiers.
3. **Zorin OS Education** — fait observé manquant. La note ne peut
   reposer sur la seule URL.

**Hésitation consignée.** Le relevé portait « 1 (max 2) » pour Linux
Mint. La colonne Note porte une note, pas une fourchette. Note retenue :
**1**, l'installation et la gestion des pilotes étant entièrement
graphiques. L'hésitation vers 2 venait de ce que les pilotes ne sont pas
installés d'office — mais le critère du niveau 2 porte sur la nécessité
d'une commande, pas sur une case à cocher dans une interface.

---

## 4. Poids de pertinence

Matrice complète : six distributions × cinq cas d'usage.

| Distribution | `OFFICE` | `GAMING` | `CREATIVE` | `DEVELOPMENT` | `EDUCATION` |
|---|---|---|---|---|---|
| Linux Mint | 4 | 3 | 4 | 4 | 4 |
| Ubuntu Studio | 4 | 3 | **5** | 3 | 2 |
| Fedora Workstation | 4 | 3 | 3 | **5** | 3 |
| CachyOS | 4 | **5** | 4 | 4 | 1 |
| Zorin OS Education | 4 | 3 | 3 | 4 | **5** |
| Xubuntu | 4 | 3 | 3 | 4 | 3 |

**Fedora Workstation** : `GAMING` 4 → 3 et `CREATIVE` 2 → 3, valeurs
du relevé vérifié, confirmées par le contrôle du 19/12/2026 (ci-dessous).
`V8__corriger_poids_fedora.sql` corrige la base.

**Notes 5 — les plus sourçables**, puisque le projet annonce lui-même sa
vocation :

| Note | Justification |
|---|---|
| Ubuntu Studio / `CREATIVE` | « Système destiné aux créatifs : production audio, production vidéo, graphisme, photographie » — page d'accueil du projet |
| CachyOS / `GAMING` | Noyau ajusté et paquets compilés pour le processeur, orientation annoncée vers le jeu |
| Fedora Workstation / `DEVELOPMENT` | Positionnement annoncé vers les développeurs, versions logicielles récentes |
| Zorin OS Education / `EDUCATION` | « For teachers and students with special tools integrated » — édition dédiée, page officielle |

**Note 1 à justifier** : CachyOS / `EDUCATION`. Une affirmation
d'impraticabilité demande une preuve. Vérifier qu'aucune logithèque
éducative n'est proposée, ou remonter la note.

**Recodage de la colonne `EDUCATION` (16/11/2026).** Chaque membre a noté les distributions séparément sur le critère « usage scolaire et éducatif » (grille de codage §4.5), puis les notes ont été comparées. Le recodage confirme les valeurs du relevé (`releve-des-distributions.xlsx`). V2 les avait mal transcrites pour Linux Mint (2 au lieu de 4) et Fedora Workstation (2 au lieu de 3) ; la migration `V3__recoder_education.sql` les corrige.

**Source de la note `GAMING` de Fedora** : `xda-developers.com`, non
officielle, est remplacée par `https://docs.fedoraproject.org/en-US/workstation-working-group/third-party-repos/` :
Steam et le pilote NVIDIA demandent l'activation de dépôts tiers.

**Contrôle par double codage (19/12/2026).** Conformément à la grille de
codage (§5.3), chaque membre a recodé seul la difficulté et les cinq
poids de trois distributions : Xubuntu, Fedora Workstation et Debian avec
bureau. Les notes retenues n'ont été reportées dans les fichiers qu'après
le codage.

| Distribution | Critère | Codeur A | Codeur B | Note avant contrôle | Note retenue |
|---|---|---|---|---|---|
| Xubuntu | difficulté | 2 | 2 | 1 | 1 |
| Xubuntu | `OFFICE` | 4 | 4 | 4 | 4 |
| Xubuntu | `GAMING` | 3 | 3 | 2 | **3** |
| Xubuntu | `CREATIVE` | 3 | 3 | 2 | **3** |
| Xubuntu | `DEVELOPMENT` | 3 | 4 | 4 | 4 |
| Xubuntu | `EDUCATION` | 4 | 3 | 3 | 3 |
| Fedora Workstation | difficulté | 2 | 2 | 3 | 3 |
| Fedora Workstation | `OFFICE` | 4 | 4 | 4 | 4 |
| Fedora Workstation | `GAMING` | 4 | 3 | 3 (base : 4) | 3 |
| Fedora Workstation | `CREATIVE` | 3 | 3 | 3 (base : 2) | 3 |
| Fedora Workstation | `DEVELOPMENT` | 5 | 5 | 5 | 5 |
| Fedora Workstation | `EDUCATION` | 3 | 4 | 3 | 3 |
| Debian avec bureau | difficulté | 3 | 4 | 3 | **4** |
| Debian avec bureau | `OFFICE` | 4 | 4 | 4 | 4 |
| Debian avec bureau | `GAMING` | 3 | 3 | 3 | 3 |
| Debian avec bureau | `CREATIVE` | 3 | 3 | 3 | 3 |
| Debian avec bureau | `DEVELOPMENT` | 4 | 4 | 4 | 4 |
| Debian avec bureau | `EDUCATION` | 4 | 3 | 3 | 3 |

**Résultat.** Entre les deux codeurs : 12 accords exacts sur 18 (67 %),
18 sur 18 à un point près, aucun écart de 2 ou plus. En ajoutant les cinq
cases `EDUCATION` recodées le 16/11/2026 : 17 accords sur 23 (74 %).

**Arbitrages**

- **Xubuntu, `GAMING` et `CREATIVE` : 2 → 3.** Les deux codeurs donnent 3.
  Une vocation de légèreté ne rend pas un usage exigeant « à
  contre-emploi » : elle est déjà portée par `is_lightweight` et par la
  phase 1 du moteur. La grille (§4.5) est précisée en ce sens.
- **Xubuntu, difficulté : 1 maintenu.** Les deux codeurs donnent 2, parce
  que la documentation décrit l'activation du dépôt `restricted` si
  l'option « logiciels tiers » n'a pas été cochée. Cette option est
  proposée par l'installateur : elle ne déclenche pas le niveau 2
  (grille §3, options de l'installateur), comme pour Linux Mint (§3).
- **Fedora Workstation, difficulté : 3 maintenu.** Les deux codeurs donnent
  2. Les codecs et le pilote NVIDIA demandent des dépôts tiers après
  l'installation, critère du niveau 3 ; la règle retient le niveau le plus
  élevé dont un critère est vérifié.
- **Fedora Workstation, `GAMING` : 3.** Steam et le pilote NVIDIA
  demandent l'activation du dépôt tiers RPM Fusion : critère de la note 3.
- **Debian avec bureau, difficulté : 3 → 4.** L'installateur impose le
  choix de l'environnement de bureau, critère du niveau 4. L'hésitation
  3-4 consignée au relevé est tranchée par la règle du niveau le plus
  élevé.
- **`EDUCATION` (Xubuntu, Fedora, Debian) : 3 maintenu.** Un logiciel
  éducatif présent dans les dépôts officiels (GCompris) ne suffit pas pour
  4 : il l'est dans presque tout le catalogue, et l'axe ne discriminerait
  plus (test de discrimination, grille §4.2).
- **Xubuntu, `DEVELOPMENT` : 4 maintenu.** L'outillage de développement
  est disponible dans les dépôts officiels et fonctionne sans
  configuration : critère de la note 4.

**Limite.** Les deux membres avaient déjà codé ces distributions ensemble
avant le contrôle (grille §5.3).

---

## 5. Disponibilité des applications par distribution

Table `application_availability`. Elle ne contient **que les
exceptions** : une application `ALL_DISTROS` n'y a aucune ligne.

Seule entrée `DISTRO_SPECIFIC` du catalogue actuel : le pilote graphique
NVIDIA propriétaire. Il est disponible partout, mais la manière de
l'obtenir varie — et c'est cette différence que l'utilisateur ressent.

| Distribution | Disponible | `install_method` |
|---|---|---|
| Linux Mint | oui | Gestionnaire de pilotes graphique, non installé par défaut |
| Ubuntu Studio | oui | Outil « Pilotes additionnels », graphique |
| Fedora Workstation | oui | Dépôt tiers RPM Fusion à activer dans Logiciels, graphique |
| CachyOS | oui | Proposé par l'installateur |
| Zorin OS Education | oui | Intégré à l'installation |
| Xubuntu | oui | Option « logiciels tiers » de l'installateur, graphique |

**⚠ Libellés à confirmer page par page.** Ils décrivent la politique de
chaque projet telle qu'elle ressort du relevé, mais chacun doit être
rattaché à une URL officielle avant toute présentation.

Fedora Workstation est rattachée depuis V5 :
`https://docs.fedoraproject.org/en-US/workstation-working-group/third-party-repos/`.

### 5.1 Logiciels et alternatives

Tables `application` et `application_alternative`, 40 logiciels depuis
V10 : 18 `NONE`, 21 `ALL_DISTROS` et le pilote NVIDIA ci-dessus.
Sources consultées le 23 décembre 2026.

**`NONE` : l'éditeur ne publie pas de version Linux.**

| Logiciel | Alternative | Source |
|---|---|---|
| Microsoft Word, Excel, PowerPoint, Outlook | LibreOffice Writer, Calc, Impress ; Thunderbird | `https://support.microsoft.com/en-us/office/system-requirements/system-requirements-for-microsoft-365-for-home-use` |
| Microsoft OneNote | Xournal++ | `https://support.microsoft.com/en-us/onenote/how-to-download-onenote` |
| Adobe Photoshop, Premiere Pro, InDesign | GIMP et Krita ; Kdenlive ; Scribus | `https://helpx.adobe.com/download-install/apps/system-requirements/creative-cloud-requirements.html` |
| Adobe Acrobat | Okular | `https://helpx.adobe.com/acrobat/desktop/get-started/learn-the-basics/tech-requirements.html` |
| Adobe Illustrator | Inkscape | `https://helpx.adobe.com/illustrator/desktop/get-started/learn-the-basics/technical-requirements.html` |
| Adobe Lightroom Classic | darktable | `https://helpx.adobe.com/lightroom-classic/desktop/introduction-to-lightroom-classic/system-requirements.html` |
| Adobe Audition | Audacity | `https://helpx.adobe.com/audition/desktop/introduction/system-requirements.html` |
| FL Studio | LMMS | `https://support.image-line.com/action/knowledgebase?ans=82` |
| Notepad++ | Kate | `https://notepad-plus-plus.org/` |
| Visual Studio | KDevelop | `https://learn.microsoft.com/en-us/visualstudio/releases/2026/vs-system-requirements` |
| AutoCAD | LibreCAD | `https://www.autodesk.com/support/technical/article/caas/sfdcarticles/sfdcarticles/AutoCAD-and-verticals-on-Linux.html` |
| Age of Empires II | 0 A.D. | `https://support.ageofempires.com/hc/en-us/articles/360054372531-What-are-the-minimum-requirements-for-Age-of-Empires-II-Definitive-Edition` |
| Valorant | aucune | `https://support.riotgames.com/en-us/valorant/support-tools/minimum-recommended-pc-specs` |

**`ALL_DISTROS` : présent dans les dépôts officiels.** Les alternatives
ci-dessus, plus VLC, Firefox et GCompris, ont été cherchées dans les
index de paquets d'Ubuntu 24.04 et 26.04 (`archive.ubuntu.com`), de
Fedora 44 (`packages.fedoraproject.org`) et d'Arch Linux, base de
CachyOS (`archlinux.org/packages`). Sous Ubuntu, les paquets Firefox et
Thunderbird installent la version Snap.

Le choix d'une alternative est un **jugement** : la source atteste que
le logiciel existe, pas qu'il remplace l'original en tout point. La
colonne `note` signale les limites connues.

---

## 6. Récapitulatif du travail restant

| # | À faire | Où |
|---|---|---|
| 1 | ~~Remplacer les sources Fedora non officielles~~ : documentation Fedora sur les dépôts tiers | §3, §4 |
| 2 | Compléter le fait observé de Zorin OS Education | §3 |
| 3 | ~~Trancher le critère d'Ubuntu Studio~~ : recodée à 1, base corrigée par V5 | §3 |
| 4 | Confirmer les valeurs héritées de Zorin Core par l'édition Education | §1, §2 |
| 5 | Rattacher chaque `install_method` à une URL officielle | §5 |
| 6 | Justifier la note 1 de CachyOS / `EDUCATION` | §4 |
| 7 | Corriger en base les poids de Fedora Workstation (`GAMING` 3, `CREATIVE` 3) par une migration | §4 |
| 8 | Recoder la difficulté de CachyOS : même hésitation 3-4 que Debian, tranchée à 4 pour Debian | §3 |
| 9 | Recoder antiX et Lubuntu en jeu et en création selon la règle de légèreté de la grille (§4.5), avant leur intégration | §4 |

Les quinze distributions restantes du relevé seront intégrées
ultérieurement, selon la même méthode.
