# Registre des attributions

Ce registre fait foi. Le relevé `releve-des-distributions.xlsx` en est
l'état de travail au 10/12/2026.
Vingt-et-une distributions ont été examinées, quatorze sont retenues et en
base (cahier des charges, §6.3) : cinq depuis la première version,
Xubuntu depuis l'US #170, et huit ajoutées par l'US #181
(`V11__ajouter_huit_distributions.sql`).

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
| Zorin OS Education 18.2 | 2048 | NULL | 35 | NULL | 1000 | 2 |
| Xubuntu 26.04.1 | 1024 | 2048 | 9 | 20 | NULL | NULL |
| Ubuntu 26.04.1 | 6144 | NULL | 25 | NULL | 2000 | 2 |
| MX Linux 25 | 1024 | 2048 | 20 | 35 | NULL | NULL |
| Bazzite 45 | 8192 | NULL | 50 | 120 | 2000 | 4 |
| Manjaro 26.1.0 | NULL | 4096 | NULL | 30 | NULL | NULL |
| Debian 13.8 | 1024 | 2048 | 10 | NULL | 1000 | NULL |
| antiX 26 | 512 | 1024 | 10 | NULL | NULL | NULL |
| Arch Linux (rolling) | 512 | NULL | 2 | NULL | NULL | NULL |
| Gentoo (rolling) | NULL | NULL | NULL | NULL | NULL | NULL |

**Sources**

| Distribution | URL |
|---|---|
| Linux Mint | `https://blog.linuxmint.com/?p=4981` |
| Ubuntu Studio | `https://ubuntustudio.org/download/` |
| Fedora Workstation | `https://docs.fedoraproject.org/en-US/release-notes/f45/` |
| CachyOS | `https://wiki.cachyos.org/installation/installation_prepare/` |
| Zorin OS Education | `https://help.zorin.com/docs/getting-started/system-requirements/` |
| Xubuntu | `https://xubuntu.org/download/` |
| Ubuntu | `https://documentation.ubuntu.com/release-notes/26.04/` |
| MX Linux | `https://raw.githubusercontent.com/MX-Linux/mx-docs/master/mxum_en.pdf` (§2.1.3) |
| Bazzite | `https://docs.bazzite.gg/Gaming/Hardware_compatibility_for_gaming/` |
| Manjaro | `https://wiki.manjaro.org/index.php/About_Manjaro/en` |
| Debian | `https://www.debian.org/releases/trixie/amd64/ch03s04.en.html` |
| antiX | `https://robin-antix.codeberg.page/antiX-FAQ/antiX26/` |
| Arch Linux | `https://wiki.archlinux.org/title/Installation_guide` |
| Gentoo | `https://wiki.gentoo.org/wiki/Handbook:AMD64/Blocks/HWReqs` |

**Observations notables**

- **Fedora Workstation publie bien une RAM minimale.** Une
  version antérieure de ce registre affirmait le contraire. Les notes de
  version de Fedora 45 publient un
  minimum (2 GHz double cœur, 4 Go, 15 Go) et une configuration
  recommandée (8 Go, 20 Go) : `V5__corriger_exigences_materielles.sql`
  corrige la base. `min_ram_mb` reste nullable pour les éditeurs qui ne
  publient pas de minimum.
- **Linux Mint ne publie plus de configuration recommandée** pour la
  22.3 (les 4 Go et 100 Go ont disparu des pages officielles) : NULL
  depuis V5.
- Quatre publient un nombre de cœurs minimal : Fedora Workstation, Zorin
  OS Education et Ubuntu (2 chacune), Bazzite (4). Ubuntu Studio annonce
  « Intel Core 2 Duo equivalent », sans fréquence ni nombre de cœurs : la
  valeur 2 de V2 était une déduction, ramenée à NULL par V5.
- **Xubuntu publie un stockage minimum de 8,6 Go**, arrondi à 9
  (entier supérieur). Les 1,5 GHz double cœur qu'elle annonce sont une
  configuration recommandée, pas minimale : `min_cpu_mhz` reste NULL.
- **Gentoo ne publie aucune exigence** pour le système installé : son
  manuel ne donne que la mémoire des supports d'installation. Toutes ses
  colonnes valent NULL, elle passe donc la phase 1 sur toute machine.
- **Manjaro ne publie que des valeurs recommandées** (4 Go, 30 Go) : les
  colonnes minimales restent NULL.
- **Aucune des quatorze ne publie de score de référence processeur.** Toutes
  annoncent une fréquence, quand elles annoncent quelque chose. La
  colonne `min_cpu_score` a donc été remplacée par `min_cpu_mhz`.

**Zorin OS Education, résolu le 26/12/2026.** La page officielle des
prérequis couvre toutes les éditions : « 1 GHz Dual Core » et 2 Go de RAM
y sont communs, seul le stockage change (« 35 GB (Education) »). Les
valeurs 1000, 2 et 2048 sont donc publiées pour l'édition Education, et
non héritées de Core : la base ne change pas.

---

## 2. Politique de pilotes et architecture

| Distribution | `ships_proprietary_drivers` | Fait observé | `supports_32bit` |
|---|---|---|---|
| Linux Mint | **FALSE** | « Proprietary drivers such as the ATI or Nvidia drivers are easy to install but **not installed by default** » | FALSE (abandonné après la version 20) |
| Ubuntu Studio | TRUE | Case à cocher dans l'installateur : « Tick the first one if you have an NVIDIA graphics card » ([source](https://www.ubuntustudio.org/help/install/)) | FALSE |
| Fedora Workstation | **FALSE** ⚠ | Voir ci-dessous | FALSE |
| CachyOS | TRUE | L'outil `chwd`, lancé pendant l'installation, installe le pilote de la carte détectée ([source](https://wiki.cachyos.org/features/chwd/chwd/)) | FALSE |
| Zorin OS Education | TRUE | Entrée de démarrage « modern NVIDIA drivers », pour les cartes produites après 2019 ; guide commun à toutes les éditions, Education citée ([source](https://help.zorin.com/docs/getting-started/install-zorin-os/)) | FALSE |
| Xubuntu | TRUE | Nouvel installateur Ubuntu : option « logiciels tiers » ([source](https://lists.snapcraft.io/archives/technical-board/2025-May/003016.html)) | FALSE |
| Ubuntu | TRUE | Option « logiciels tiers » de l'installateur ([source](https://ubuntu.com/desktop/docs/en/latest/tutorial/install-ubuntu-desktop/)) | FALSE |
| MX Linux | **FALSE** | Outil « Nvidia driver installer » à lancer après l'installation ([source](https://mxlinux.org/wiki/help-files/help-amd-ati-and-nvidia-installers/)) | FALSE (« Beginning with MX-25, MX Linux only offers 64-bit architecture », manuel officiel §2.1.1) |
| Bazzite | TRUE | « built in Nvidia drivers », image choisie selon la carte ([source](https://bazzite.gg/)) | FALSE (architecture publiée : « x86-64 », page d'exigences du §1) |
| Manjaro | TRUE | Entrée de démarrage « Boot with proprietary drivers » ([source](https://wiki.manjaro.org/index.php?title=UEFI_-_Install_Guide)) | FALSE ([32 bits abandonné](https://lists.manjaro.org/pipermail/manjaro-general/Week-of-Mon-20170828/000531.html) en novembre 2017) |
| Debian | **FALSE** | Dépôts contrib et non-free à activer, puis paquet à installer ([source](https://wiki.debian.org/NvidiaGraphicsDrivers)) | FALSE (i386 n'est plus installable depuis Debian 13) |
| antiX | **FALSE** | Configuration NVIDIA rangée en « Post Installation » ([source](https://robin-antix.codeberg.page/antiX-FAQ/antiX26/)) | **TRUE** (versions 32 et 64 bits, même page) |
| Arch Linux | TRUE | Proposé par `archinstall` pendant l'installation ([source](https://wiki.archlinux.org/title/NVIDIA)) | FALSE |
| Gentoo | **FALSE** | Pilote compilé après l'installation ([source](https://wiki.gentoo.org/wiki/NVIDIA/nvidia-drivers)) | **TRUE** ([manuel x86](https://wiki.gentoo.org/wiki/Handbook:X86) maintenu) |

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
| antiX | **TRUE** | « fast, lightweight and easy to install », dans un environnement « suitable for old and new computers » | https://antixlinux.com/ |
| MX Linux | FALSE | « It is a mid-weight OS » : le projet se dit de poids moyen | Manuel officiel (§1.2.2), URL au §1 |
| Arch Linux | FALSE ⚠ | « a lightweight and flexible Linux® distribution » : voir ci-dessous | https://archlinux.org/ |
| Les dix autres | FALSE | Aucune vocation de légèreté relevée | Pages officielles du §1 |

**Hésitation consignée : Arch Linux.** Sa page d'accueil emploie le mot
« lightweight », sans parler de matériel modeste ou ancien ni d'économie
de ressources. Il est lu ici comme « livrée avec le minimum », ce que la
difficulté porte déjà : `FALSE`.

---

## 3. Niveau de difficulté

| Distribution | Note | Critère déclenchant (repris de la grille) | Fait observé | Source |
|---|---|---|---|---|
| Linux Mint | 1 | Installation entièrement graphique ; aucune commande nécessaire pour un usage courant | Tout est en interface graphique, système prêt à l'emploi | Guide d'installation officiel |
| Ubuntu Studio | 1 | Installation entièrement graphique, sans choix technique ; pilotes détectés et proposés automatiquement ; aucune commande nécessaire pour un usage courant | Installateur Ubuntu graphique (option logiciels tiers) ; outil graphique « Ubuntu Studio Installer » pour ajouter des flux de travail | `https://ubuntustudio.org/download/` |
| Fedora Workstation | 3 | Configuration post-installation attendue (dépôts tiers, codecs, pilotes) | Pilote NVIDIA et codecs multimédias complets dans des dépôts tiers (RPM Fusion) à activer après l'installation | `https://docs.fedoraproject.org/en-US/workstation-working-group/third-party-repos/` |
| CachyOS | 4 | L'installation impose des choix techniques (sélection de l'environnement de bureau) | L'installateur fait choisir le bureau (« Please select only one Desktop Environment during the installation ») ; liste d'étapes post-installation, dont plusieurs en ligne de commande | `https://wiki.cachyos.org/installation/desktop_environments/` ; `https://wiki.cachyos.org/configuration/post_install_setup/` |
| Zorin OS Education | 1 | Installation entièrement graphique ; installation de logiciels par une logithèque graphique ; aucune commande nécessaire pour un usage courant | Guide d'installation commun à toutes les éditions, Education citée (clé USB de 16 Go) : installateur graphique, entrée de démarrage avec pilotes NVIDIA ; logithèque « Software », méthode recommandée ; mises à jour par l'outil graphique « Software Updater » | `https://help.zorin.com/docs/getting-started/install-zorin-os/` ; `https://help.zorin.com/docs/apps-games/install-apps/` ; `https://help.zorin.com/docs/getting-started/upgrade-zorin-os/` |
| Xubuntu | 1 | Installation entièrement graphique, sans choix technique ; pilotes détectés et proposés automatiquement ; aucune commande nécessaire pour un usage courant | Nouvel installateur Ubuntu, graphique, avec option « logiciels tiers » (pilotes, codecs) ; logithèque, mises à jour et pilotes additionnels en interface graphique | `https://docs.xubuntu.org/user/C/installation.html` ; `https://docs.xubuntu.org/user/C/software-management.html` |
| Ubuntu | 1 | Installation entièrement graphique, sans choix technique ; pilotes détectés et proposés automatiquement ; aucune commande nécessaire pour un usage courant | Installateur graphique avec option « logiciels tiers » ; App Center ; pilotes gérables par « Additional Drivers » | `https://ubuntu.com/desktop/docs/en/latest/tutorial/install-ubuntu-desktop/` |
| MX Linux | 2 | Installation graphique ; une opération courante peut nécessiter une commande ponctuelle documentée | Installateur graphique ; l'outil d'installation du pilote NVIDIA pose ses questions en mode texte | `https://mxlinux.org/wiki/help-files/help-amd-ati-and-nvidia-installers/` |
| Bazzite | 2 | Installation graphique ; une opération courante peut nécessiter une commande ponctuelle documentée | Installation graphique, logithèque Bazaar ; certaines opérations, comme changer d'image, se font en terminal | `https://bazzite.gg/` |
| Manjaro | 2 | Installation graphique ; une opération courante peut nécessiter une commande ponctuelle documentée | Installateur graphique ; entrée de démarrage « Boot with proprietary drivers » | `https://wiki.manjaro.org/index.php?title=UEFI_-_Install_Guide` |
| Debian | 4 | L'installation impose des choix techniques (sélection de l'environnement de bureau) | L'installateur fait choisir le bureau ; le pilote NVIDIA demande de modifier les dépôts en terminal | `https://www.debian.org/releases/trixie/amd64/` ; `https://wiki.debian.org/NvidiaGraphicsDrivers` |
| antiX | 3 | Configuration post-installation attendue (dépôts tiers, codecs, pilotes) ; la documentation suppose des notions de terminal | Installateur graphique ; pilote NVIDIA à configurer après l'installation avec ddm-mx ou smxi | `https://github.com/gazelle-installer/gazelle-installer` ; `https://robin-antix.codeberg.page/antiX-FAQ/antiX26/` |
| Arch Linux | 4 | L'installation impose des choix techniques (partitionnement, environnement de bureau) ; terminal nécessaire régulièrement | Assistant `archinstall` en mode texte | `https://man.archlinux.org/man/archinstall.1.en` |
| Gentoo | 5 | Installation en ligne de commande ; système assemblé composant par composant | Installation depuis une archive stage 3, puis configuration du noyau | `https://wiki.gentoo.org/wiki/Handbook:AMD64` |

**Trois corrections faites**

1. **Ubuntu Studio — résolu le 11/12/2026.** « La richesse du
   préinstallé peut désorienter » n'étant pas un critère de la grille
   (§3), la distribution a été recodée sur les critères existants :
   niveau 1. `V5__corriger_exigences_materielles.sql` corrige la base.
2. **Fedora Workstation, résolu le 19/12/2026.** Les sources
   `techhut.tv` et une vidéo sont remplacées par la documentation
   officielle de Fedora sur les dépôts tiers.
3. **Zorin OS Education, résolu le 26/12/2026.** Le fait observé est
   relevé sur l'aide officielle, note 1 confirmée. Le partitionnement
   manuel est une option, pas une étape imposée : il
   ne déclenche pas le niveau 4. Après l'installation, le pilote NVIDIA
   s'active dans l'onglet graphique « Additional Drivers »
   (`https://help.zorin.com/docs/hardware/activate-nvidia-drivers/`),
   sans commande. Limite : aucune page consultée n'atteste que les mises
   à jour sont annoncées par une notification.

**Distributions ajoutées par l'US #181.**

- **Debian : 4**, et non le 3 du relevé : note arbitrée lors du contrôle
  par double codage du 19/12/2026 (§4).
- **antiX : 3 confirmé.** Le relevé laissait ouvert le type
  d'installateur (« si texte, niveau 4 »). Le projet gazelle-installer se
  présente comme « default GUI installer for MX and antiX » : il est
  graphique.
- **MX Linux et Manjaro : hésitation 1-2, note retenue 2.** Pour MX
  Linux, l'outil de pilotes pose ses questions en mode texte. Pour
  Manjaro, aucun fait officiel n'a été relevé sur la logithèque et les
  mises à jour.
- **Arch Linux : 4**, avec l'assistant `archinstall` comme parcours de
  référence (décision d'équipe du 10/12/2026). Le guide manuel relèverait
  du niveau 5.

**Hésitation consignée.** Le relevé portait « 1 (max 2) » pour Linux
Mint. La colonne Note porte une note, pas une fourchette. Note retenue :
**1**, l'installation et la gestion des pilotes étant entièrement
graphiques. L'hésitation vers 2 venait de ce que les pilotes ne sont pas
installés d'office — mais le critère du niveau 2 porte sur la nécessité
d'une commande, pas sur une case à cocher dans une interface.

**Hésitation tranchée : CachyOS, 3 → 4 (26/12/2026, décision des deux
membres, tâche #218).** L'installateur fait choisir l'environnement de
bureau, critère du niveau 4. Un bureau est présélectionné, mais c'est
aussi le cas chez Debian (GNOME par défaut,
`https://www.debian.org/releases/trixie/amd64/ch06s03.en.html`), notée 4
pour ce même critère : deux distributions dans la même situation
reçoivent la même note. Le critère du niveau 3 (étapes après
l'installation) reste vérifié, mais la règle retient le niveau le plus
élevé. `V12__corriger_notes_cachyos.sql` corrige la base.

---

## 4. Poids de pertinence

Matrice complète : quatorze distributions × cinq cas d'usage.

| Distribution | `OFFICE` | `GAMING` | `CREATIVE` | `DEVELOPMENT` | `EDUCATION` |
|---|---|---|---|---|---|
| Linux Mint | 4 | 3 | 4 | 4 | 4 |
| Ubuntu Studio | 4 | 3 | **5** | 3 | 2 |
| Fedora Workstation | 4 | 3 | 3 | **5** | 3 |
| CachyOS | 4 | 4 | 4 | 4 | 3 |
| Zorin OS Education | 4 | 3 | 3 | 4 | **5** |
| Xubuntu | 4 | 3 | 3 | 4 | 3 |
| Ubuntu | 4 | 3 | 4 | 4 | 3 |
| MX Linux | 4 | 3 | 3 | 4 | 3 |
| Bazzite | 4 | **5** | 3 | 3 | 2 |
| Manjaro | 4 | 4 | 4 | 4 | 3 |
| Debian | 4 | 3 | 3 | 4 | 3 |
| antiX | 3 | 3 | 3 | 3 | 2 |
| Arch Linux | 3 | 3 | 3 | 4 | 2 |
| Gentoo | 3 | 3 | 3 | 4 | 2 |

**Fedora Workstation** : `GAMING` 4 → 3 et `CREATIVE` 2 → 3, valeurs
du relevé vérifié, confirmées par le contrôle du 19/12/2026 (ci-dessous).
`V8__corriger_poids_fedora.sql` corrige la base.

**Notes 5 — les plus sourçables**, puisque le projet annonce lui-même sa
vocation :

| Note | Justification |
|---|---|
| Ubuntu Studio / `CREATIVE` | « Système destiné aux créatifs : production audio, production vidéo, graphisme, photographie » — page d'accueil du projet |
| Bazzite / `GAMING` | Steam et Lutris préinstallés, distribution orientée jeu (`https://bazzite.gg/`) |
| Fedora Workstation / `DEVELOPMENT` | Positionnement annoncé vers les développeurs, versions logicielles récentes |
| Zorin OS Education / `EDUCATION` | « For teachers and students with special tools integrated » — édition dédiée, page officielle |

**CachyOS, `EDUCATION` : 1 → 3 (26/12/2026, décision des deux membres,
tâche #217).** La note 1 (« impraticable en l'état ») n'avait pas de
preuve, et les sources la contredisent : GCompris est dans les dépôts
d'Arch Linux et de CachyOS
(`https://archlinux.org/packages/extra/x86_64/gcompris-qt/`,
`https://packages.cachyos.org/package/extra/x86_64/gcompris-qt`) et
s'installe avec l'outil graphique « Package Installer »
(`https://wiki.cachyos.org/configuration/post_install_setup/`). La note 3
est celle de Debian, Xubuntu et Fedora Workstation dans la même
situation : un logiciel éducatif présent dans les dépôts ne suffit pas
pour 4 (arbitrages du 19/12/2026, ci-dessous).

**CachyOS, `GAMING` : 5 → 4 (26/12/2026, même décision).** La note 5
demande une vocation annoncée ou un outillage préinstallé (grille §4.5).
L'édition de bureau, celle du catalogue, cite le jeu parmi d'autres
usages (« Browse, develop, create, and game »,
`https://cachyos.org/download/`), et ses paquets de jeu s'ajoutent après
l'installation, avec un bouton
(`https://wiki.cachyos.org/configuration/gaming/`). Seule l'édition pour
consoles portables annonce des outils de jeu préinstallés. Bazzite reste
la cible explicite de cet axe.

`V12__corriger_notes_cachyos.sql` corrige les deux poids en base.

**Recodage de la colonne `EDUCATION` (16/11/2026).** Chaque membre a noté les distributions séparément sur le critère « usage scolaire et éducatif » (grille de codage §4.5), puis les notes ont été comparées. Le recodage confirme les valeurs du relevé (`releve-des-distributions.xlsx`). V2 les avait mal transcrites pour Linux Mint (2 au lieu de 4) et Fedora Workstation (2 au lieu de 3) ; la migration `V3__recoder_education.sql` les corrige.

**Source de la note `GAMING` de Fedora** : `xda-developers.com`, non
officielle, est remplacée par `https://docs.fedoraproject.org/en-US/workstation-working-group/third-party-repos/` :
Steam et le pilote NVIDIA demandent l'activation de dépôts tiers.

**antiX, `GAMING` et `CREATIVE` : 2 → 3.** Le relevé notait 2 parce que la
distribution est très allégée. La règle de vocation de légèreté (grille
§4.5), précisée depuis, interdit ce motif : l'outillage s'installe depuis
les dépôts, donc 3 ou 4. La note 3 est retenue, comme pour Debian, sur
laquelle antiX est fondée.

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

| Distribution | Disponible | `install_method` | Source |
|---|---|---|---|
| Linux Mint | oui | Gestionnaire de pilotes graphique, non installé par défaut | `https://linuxmint-installation-guide.readthedocs.io/en/latest/drivers.html` ; `https://linuxmint.com/rel_wilma.php` |
| Ubuntu Studio | oui | Option logiciels tiers de l'installateur, graphique | `https://www.ubuntustudio.org/help/install/` |
| Fedora Workstation | oui | Dépôt tiers RPM Fusion à activer dans Logiciels, graphique | `https://docs.fedoraproject.org/en-US/workstation-working-group/third-party-repos/` |
| CachyOS | oui | Installé automatiquement par l'installateur, selon la carte détectée | `https://wiki.cachyos.org/features/chwd/chwd/` |
| Zorin OS Education | oui | Intégré à l'installation | `https://help.zorin.com/docs/getting-started/install-zorin-os/` |
| Xubuntu | oui | Option « logiciels tiers » de l'installateur, graphique | `https://docs.xubuntu.org/user/C/installation.html` |
| Ubuntu | oui | Option logiciels tiers de l'installateur, graphique | `https://ubuntu.com/desktop/docs/en/latest/tutorial/install-ubuntu-desktop/` |
| MX Linux | oui | Outil Nvidia driver installer des MX Tools, après l'installation | `https://mxlinux.org/wiki/help-files/help-amd-ati-and-nvidia-installers/` |
| Bazzite | oui | Intégré à l'image à choisir au téléchargement selon la carte graphique | `https://bazzite.gg/` |
| Manjaro | oui | Entrée de démarrage « proprietary drivers » du support d'installation | `https://wiki.manjaro.org/index.php?title=UEFI_-_Install_Guide` |
| Debian | oui | Dépôts contrib et non-free à activer, puis paquet à installer, en ligne de commande | `https://wiki.debian.org/NvidiaGraphicsDrivers` |
| antiX | oui | Application du centre de contrôle ou outils smxi, après l'installation | `https://robin-antix.codeberg.page/antiX-FAQ/antiX26/` |
| Arch Linux | oui | Proposé par l'assistant d'installation archinstall | `https://github.com/archlinux/archinstall/blob/master/archinstall/lib/hardware.py` |
| Gentoo | oui | Pilote compilé après l'installation, en ligne de commande | `https://wiki.gentoo.org/wiki/NVIDIA/nvidia-drivers` |

**Libellés vérifiés page par page le 26/12/2026.** Quatre ne
correspondaient pas à leur source et sont corrigés par
`V13__corriger_libelles_pilote_nvidia.sql` : Ubuntu Studio (un outil
d'après installation, en contradiction avec le `TRUE` du §2), CachyOS
(« proposé » pour une installation automatique), Manjaro (l'entrée ne
s'appelle plus « nonfree ») et antiX (la FAQ conseille d'abord une
application graphique). Aucune note ni aucun booléen ne change.

**Limites relevées sur ces pages.** Le pilote fourni ne couvre pas
toutes les cartes : celles d'après 2019 pour l'entrée de démarrage de
Zorin OS, Turing et plus récentes pour `archinstall`. Le wiki de Debian
signale que le pilote de ses dépôts n'est plus maintenu et ne gère pas
les RTX 50xx.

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
Fedora 44 et 45 (`packages.fedoraproject.org`) et d'Arch Linux, base de
CachyOS (`archlinux.org/packages`). Sous Ubuntu, les paquets Firefox et
Thunderbird installent la version Snap.

Le choix d'une alternative est un **jugement** : la source atteste que
le logiciel existe, pas qu'il remplace l'original en tout point. La
colonne `note`, présente seulement en base, garde les limites connues ;
le site ne l'affiche pas.

---

## 6. Récapitulatif du travail restant

| # | À faire | Où |
|---|---|---|
| 1 | ~~Remplacer les sources Fedora non officielles~~ : documentation Fedora sur les dépôts tiers | §3, §4 |
| 2 | ~~Compléter le fait observé de Zorin OS Education~~ : relevé sur l'aide officielle, note 1 confirmée | §3 |
| 3 | ~~Trancher le critère d'Ubuntu Studio~~ : recodée à 1, base corrigée par V5 | §3 |
| 4 | ~~Confirmer les valeurs héritées de Zorin Core par l'édition Education~~ : publiées pour toutes les éditions, base inchangée | §1, §2 |
| 5 | ~~Rattacher chaque `install_method` à une URL officielle~~ : fait pour les quatorze distributions, quatre libellés corrigés par V13 | §5 |
| 6 | ~~Justifier la note 1 de CachyOS / `EDUCATION`~~ : note remontée à 3 ; `GAMING` ramenée de 5 à 4, base corrigée par V12 | §4 |
| 7 | ~~Corriger en base les poids de Fedora Workstation~~ : `GAMING` 3 et `CREATIVE` 3, base corrigée par V8 | §4 |
| 8 | ~~Recoder la difficulté de CachyOS~~ : 4, comme Debian, base corrigée par V12 | §3 |
| 9 | ~~Recoder antiX en jeu et en création~~ : 3 et 3 (V11). Lubuntu n'est pas intégrée ; à recoder si elle l'est un jour | §4 |
| 10 | ~~Consolider la difficulté de Manjaro~~ : note 2 conservée, hésitation 1-2 assumée faute de fait officiel sur la logithèque et les mises à jour | §3 |
| 11 | ~~Consolider la difficulté de MX Linux~~ : note 2 conservée, l'outil de pilotes pose ses questions en mode texte ; hésitation 1-2 assumée | §3 |

Les sept distributions écartées du catalogue, et leurs motifs, figurent au
cahier des charges (§6.3).
