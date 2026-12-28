# LinuxRecommendation

Application web qui filtre un catalogue de distributions Linux selon la
configuration matérielle et le profil de l'utilisateur, classe les résultats
selon des pondérations publiées, et justifie chaque classement.

Projet d'intégration de développement pour un Bachelier en informatique de
gestion, 2026-2027.

## État

Application fonctionnelle, de la base de données à l'interface : questionnaire,
import d'un rapport DxDiag, trois distributions classées et expliquées, fiches
et alternatives logicielles.

Site en ligne : http://linux-recommendation.duckdns.org/

| Le formulaire | Les résultats |
|---|---|
| ![Formulaire du site : niveau 1, bureautique et usage scolaire cochés, système léger demandé](docs/images/site-formulaire.png) | ![Résultats du site : Xubuntu 88 sur 100, Zorin OS Education 80, Ubuntu 72, avec les motifs de chaque classement](docs/images/site-resultats.png) |

Le site répond en HTTP, sans HTTPS, selon la consigne de l'enseignant.
Certains navigateurs, comme Brave, peuvent donc afficher un
avertissement à la première visite : choisir de continuer vers le site. Si
l'adresse passe en `https://`, la retaper en entier avec `http://`.

Le catalogue contient **quatorze distributions réelles**, relevées sur les
sites et documentations officiels : Linux Mint, Ubuntu, Ubuntu Studio,
Xubuntu, Zorin OS Education, MX Linux, Bazzite, Manjaro, Fedora
Workstation, CachyOS, antiX, Debian, Arch Linux et Gentoo.
Vingt-et-une distributions ont été examinées ; les sept écartées et leurs
motifs figurent au §6.3 du cahier des charges.

Chaque valeur est consignée dans `docs/registre-des-attributions.md`
avec son fait observé et sa source. Les hésitations
assumées y sont signalées.

## Architecture

```
Navigateur
    |
    v
web (React + Vite, servi par nginx)
    |                          |
    | recommandations          | usages, fiches, logiciels
    v                          v
recommendation-service  --->  catalog-service  --->  MySQL
  moteur de scoring            catalogue             (ou MongoDB)
  SANS ÉTAT                    seul accès aux données
```

| Composant | Technologie | Port |
|---|---|---|
| `web` | React 18, Vite, nginx | 5173 en local, 80 en ligne |
| `recommendation-service` | Java 21, Spring Boot | 8082 |
| `catalog-service` | Java 21, Spring Boot, JPA, Flyway, Spring Data MongoDB | 8081 |
| base de données | MySQL 8.4 LTS (profil `mysql`, par défaut) | interne |
| base alternative | MongoDB 7 (profil `mongo`) | interne |

## Démarrage

**La première fois**, créer le fichier `.env` à la racine du dépôt
(Git Bash, Linux ou macOS). Le dépôt est public : il ne contient aucun
mot de passe, chaque poste a les siens.

```bash
cp .env.example .env
openssl rand -hex 24      # à lancer trois fois, une valeur par variable
```

Dans `.env`, renseigner `DB_PASSWORD`, `DB_ROOT_PASSWORD` et
`MONGO_ROOT_PASSWORD`, et laisser le reste vide. Ce fichier est exclu
par `.gitignore`. Sans lui, Docker Compose refuse de démarrer en nommant
la variable absente.

Ensuite, à chaque fois :

```bash
docker compose up --build
```

Puis ouvrir http://localhost:5173

Vérifier que les services répondent :

```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

Le catalogue :

```bash
curl http://localhost:8081/api/v1/distributions
```

Une recommandation complète :

```bash
curl -X POST http://localhost:8082/api/v1/recommendations \
  -H "Content-Type: application/json" \
  -d '{"ramMb":8192,"storageGb":256,"cpuMhz":3000,"cpuCores":4,
       "is32bitOnly":false,"hasProprietaryGpu":true,"skillLevel":2,
       "selectedUseCases":["OFFICE","GAMING"],"prefersLightweight":true}'
```

`prefersLightweight` est facultatif (`false` par défaut) : coché, il
ajoute un bonus aux distributions dont la légèreté est une vocation
annoncée (Xubuntu et antiX). Sans ce champ, le classement est le même qu'avant.

### Basculer vers MongoDB

`docker compose up` démarre les deux bases, sans port publié pour l'une
ni pour l'autre. La variable d'environnement `SPRING_PROFILES_ACTIVE`
décide laquelle `catalog-service` utilise (exigence NF-03) : `mysql` par
défaut, ou `mongo`.

```powershell
$env:SPRING_PROFILES_ACTIVE = "mongo"      # PowerShell
docker compose up -d
Remove-Item Env:SPRING_PROFILES_ACTIVE     # le prochain "up" reviendra à mysql
```

```bash
SPRING_PROFILES_ACTIVE=mongo docker compose up -d     # Linux / macOS
```

Aucune recompilation : l'image est la même, seul l'adaptateur change. Au
démarrage, `catalog-service` charge les données de référence depuis
`mongo/donnees-de-reference.json`. `docker compose up -d` rend la main
avant que Spring ait fini de démarrer : attendre que
http://localhost:8081/actuator/health réponde `UP`.

**Démonstration automatique** (Windows) : le script démarre en mysql,
bascule en mongo, compare les réponses de l'API, puis revient à mysql.

```powershell
powershell -ExecutionPolicy Bypass -File .\docs\demo-bascule.ps1
```

Le déroulé pour la défense est dans `docs/demo-bascule.md`.

Le mot de passe de MongoDB (`MONGO_ROOT_PASSWORD`) n'est lu qu'à la
création du volume. Pour en changer sans perdre les données MySQL :

```bash
docker compose rm -sf mongo
docker volume rm linux-recommendation_mongo-data
```

Le préfixe `linux-recommendation_` est le nom du dossier du dépôt :
`docker volume ls` donne le nom exact sur votre poste.

Même règle pour MySQL. Si `catalog-service` s'arrête sur
« Access denied for user 'linuxreco' », le volume `mysql-data` a été créé
avec un autre mot de passe que celui du `.env`. En développement,
`docker compose down -v` puis `docker compose up --build` repart d'une
base vide, remplie à nouveau depuis les fichiers du dépôt.

### En cas d'erreur de checksum Flyway

Si `catalog-service` refuse de démarrer avec un message de ce genre :

```
Migration checksum mismatch for migration version 1
-> Applied to database : 1588471024
-> Resolved locally    : 902318774
```

c'est que votre base locale a appliqué une version de
`V1__init_schema.sql` différente de celle du dépôt. Le fichier a été
corrigé après coup (commit `598ef11`, une coquille à la ligne 134), et Flyway
refuse de continuer quand le contenu d'une migration déjà appliquée ne
correspond plus à son empreinte enregistrée.

**La solution, en développement :** repartir d'une base vide.

```bash
docker compose down -v
docker compose up --build
```

Le `-v` supprime les volumes `mysql-data` et `mongo-data`. Flyway
rejoue alors toutes les migrations dans l'ordre, et `catalog-service`
recharge `mongo/donnees-de-reference.json` au prochain démarrage en
profil mongo. **Toutes les données locales sont perdues**, sans
conséquence ici : le contenu vient entièrement des fichiers du dépôt.

`flyway repair` existe et met à jour l'empreinte sans toucher aux
données, mais il suppose que la base reflète déjà le schéma corrigé. Si
la correction changeait la structure et non un simple libellé, `repair`
masquerait l'écart au lieu de le résoudre.

#### La règle à retenir

**Une migration déjà appliquée ne se modifie plus.** Toute correction
passe par un nouveau fichier `V<n>__…`.

C'est précisément la raison d'être de `V3__recoder_education.sql` et de
`V4__accentuer_libelles_cas_usage.sql` : plutôt que de retoucher V2, on
ajoute une migration qui corrige. Ainsi une base de production, où
`down -v` est hors de question, se met à jour en appliquant simplement
les migrations manquantes.

La correction de V1 est une exception tolérée parce qu'aucune base de
production n'existait encore. Elle ne doit plus se reproduire : le site
est en ligne.

## Mise en ligne

Déploiement sur une machine virtuelle, avec les images publiées
sur Docker Hub (cahier §9.2 et §9.3). La VM ne compile rien : elle télécharge les
images que la chaîne d'intégration a construites et testées.
L'installation initiale est manuelle (étapes 1 à 6) ; ensuite, chaque
release est déployée automatiquement par la CI.

Quatre fichiers interviennent :

| Fichier | Rôle |
|---|---|
| `docker-compose.prod.yml` | la pile de production, commité |
| `.env.example` | les noms des variables, commité, **sans valeurs** |
| `.env` | les valeurs réelles, **uniquement sur la VM**, jamais commité |
| `deploiement/deployer-linuxreco.sh` | le script de déploiement, commité, installé sur la VM |

### Un seul port public

Le navigateur appelle l'API sur **la même origine que la page**
(`/api/v1/...`), et nginx relaie par le réseau interne de Docker :
vers `recommendation-service` par défaut, vers `catalog-service` pour
les seules routes du catalogue dont le front a besoin
(`/api/v1/use-cases`, `/api/v1/distributions` et
`/api/v1/applications`). Les autres routes du catalogue ne sont pas
exposées au navigateur. Trois conséquences :

- aucune adresse de serveur n'est inscrite dans les images, qui sont
  donc identiques quel que soit l'hébergeur ;
- changer d'hébergeur ou d'adresse IP ne demande aucune reconstruction ;
- le front et l'API partagent l'origine, donc le CORS ne joue plus.

Seul le port **80** est exposé. MySQL, `catalog-service` et
`recommendation-service` restent sur le réseau interne.

### 1. Publier les images

Ne dépend d'aucun serveur : cette étape peut être faite avant même que
la VM existe.

Aucun tag n'est posé à la main. Après chaque merge sur `main`,
release-please tient à jour une pull request « chore: release main ».
La fusionner crée une release par service modifié
(`catalog-service-v0.2.1`, par exemple), puis publie l'image de ce
service, et de lui seul, avec son numéro de version :

```
kerngezond/linux-reco-catalog:0.2.1
```

Chaque service a donc son propre numéro. Les versions à déployer se
lisent dans les releases GitHub du dépôt.

Pour publier une version à la main (rattrapage d'une release sans
image) : *Actions* → *Publier les images* → *Run workflow*, en
renseignant le dossier (`catalog-service`), l'image
(`linux-reco-catalog`) et la version (`0.2.1`). Le workflow construit
le code de la branche ou du tag choisi dans *Use workflow from*, avec
le `publish.yml` de ce même point de l'historique :

- choisir **le tag de la release** quand celle-ci est postérieure au
  passage à Docker Hub ;
- sinon, choisir `main`, à condition que le dossier du service n'ait
  pas changé depuis le tag
  (`git diff --stat <tag> main -- <dossier>` doit être vide). Sans cette
  vérification, l'image porterait le numéro de version sans en contenir
  le code (NF-08).

Vérifier que les trois dépôts Docker Hub sont **publics** :
hub.docker.com → le dépôt → *Settings* → *Visibility*. L'offre
gratuite n'autorise qu'un seul dépôt privé ; un dépôt privé obligerait
la VM à s'authentifier.

Contrôle depuis n'importe quelle machine équipée de Docker, sans
`docker login` :

```bash
docker pull kerngezond/linux-reco-catalog:0.2.1
```

Sans authentification, Docker Hub limite les téléchargements à
100 par tranche de 6 heures et par adresse IP : largement suffisant pour un
déploiement (4 images), mais à garder en tête en cas d'essais répétés.

### 2. Préparer la VM

Créer la machine, puis :

```bash
sudo apt update && sudo apt install -y docker.io docker-compose-v2 nano
sudo usermod -aG docker $USER      # puis se reconnecter
docker version                     # doit répondre sans sudo
```

Dans le pare-feu, n'ouvrir que **80** et **22** (SSH). Attribuer une
adresse IP **statique** : une adresse éphémère change au redémarrage et
l'URL communiquée ne répondrait plus.

### 3. Installer la pile

```bash
mkdir -p ~/linuxreco && cd ~/linuxreco
# y placer docker-compose.prod.yml et .env.example
cp .env.example .env
nano .env                          # tout renseigner, sauf MONGO_ROOT_PASSWORD
chmod 600 .env
```

Pour engendrer les mots de passe :

```bash
openssl rand -hex 24
```

### 4. Démarrer

```bash
docker compose -f docker-compose.prod.yml up -d
docker compose -f docker-compose.prod.yml ps
```

Si une variable manque ou reste vide, le démarrage échoue en la nommant.
C'est voulu : aucun mot de passe par défaut n'existe en production.

### 5. Vérifier

```bash
curl http://<adresse-de-la-VM>/actuator/health     # attendu : {"status":"UP"}
```

Puis ouvrir `http://<adresse-de-la-VM>/` dans un navigateur et lancer une
recommandation complète.

### 6. Activer le déploiement continu

Après chaque release, le job `deployer` de `release-please.yml` se
connecte en SSH à la VM et met à jour le seul service publié. La clé
de la CI ne peut lancer **qu'une seule commande**, le script
`deployer-linuxreco`, qui n'accepte que `<service> <version>` :
même volée, elle ne donne pas de shell sur la VM.

**Sur la VM**, installer le script (propriétaire root, l'utilisateur ne
peut pas le modifier) :

```bash
curl -fsSL https://raw.githubusercontent.com/KernGezondDenker/linux-recommendation/main/deploiement/deployer-linuxreco.sh -o /tmp/deployer-linuxreco.sh
sudo install -o root -g root -m 755 /tmp/deployer-linuxreco.sh /usr/local/bin/deployer-linuxreco
```

Relancer ces deux commandes chaque fois que le script change dans le
dépôt : la CI déploie les images, jamais le script lui-même.

**Sur un poste**, créer une clé réservée à la CI, sans passphrase
(appuyer deux fois sur Entrée) :

```powershell
ssh-keygen -t ed25519 -f ci-linuxreco -C "ci-github-linuxreco"
```

Ajouter la clé publique dans `~/.ssh/authorized_keys` de l'utilisateur
propriétaire de la pile, **précédée des restrictions**, sur une seule ligne :

```
restrict,command="/usr/local/bin/deployer-linuxreco" ssh-ed25519 AAAA... ci-github-linuxreco
```

Relever la clé d'hôte de la VM, **sur la VM** (lue localement, elle n'a
pas besoin d'être vérifiée) :

```bash
echo "<adresse-de-la-VM> $(cut -d' ' -f1,2 /etc/ssh/ssh_host_ed25519_key.pub)"
```

**Sur GitHub** : *Settings* → *Environments* → `production`, limité à
la branche `main`, avec :

| Nom | Type | Valeur |
|---|---|---|
| `VM_SSH_KEY` | secret | contenu complet de la clé privée `ci-linuxreco` |
| `VM_HOST` | variable | adresse IP de la VM |
| `VM_USER` | secret | utilisateur propriétaire de la pile |
| `VM_KNOWN_HOSTS` | variable | la ligne relevée ci-dessus |

Une fois le secret enregistré, supprimer la clé privée du poste.

Contrôle depuis la VM, sans la clé :

```bash
SSH_ORIGINAL_COMMAND="ls" deployer-linuxreco     # attendu : refuse : service inconnu
```

### Déployer une version suivante

Rien à faire sur la VM : fusionner la pull request « chore: release main »
suffit. Le workflow publie l'image du service, puis le job `deployer`
télécharge l'image, écrit la nouvelle version dans `.env` et recrée le
seul conteneur concerné. Il vérifie enfin deux routes : `/actuator/health`,
servie par `recommendation-service`, et `/api/v1/use-cases`, qui traverse
`catalog-service` et MySQL. Un échec rend le job rouge dans l'onglet
*Actions*, par exemple si une migration empêche le catalogue de démarrer.

Le volume `mysql-data` survit à l'opération : les données sont
conservées et Flyway applique les migrations manquantes au démarrage.

**Déploiement manuel et retour arrière**, sur la VM, avec le même script :

```bash
SSH_ORIGINAL_COMMAND="catalog 0.2.1" deployer-linuxreco
```

La version est écrite dans `.env` : un `docker compose up -d` lancé
ensuite à la main la conserve.

### Sauvegarder et restaurer la base

Les données de référence reviennent avec les migrations Flyway, mais pas
les sessions enregistrées (US #129). Sauvegarder avant une release du
catalogue, avant la remise et avant l'oral. **Sur la VM** :

```bash
cd ~/linuxreco
docker compose -f docker-compose.prod.yml exec -T mysql sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysqldump --single-transaction --no-tablespaces -u$MYSQL_USER $MYSQL_DATABASE' > ~/sauvegarde-$(date +%F).sql
tail -n 1 ~/sauvegarde-$(date +%F).sql     # attendu : -- Dump completed on ...
```

Sans la ligne `Dump completed`, le fichier est incomplet. Le copier
ensuite hors de la VM : il disparaîtrait avec elle. Il contient les
sessions, donc ne jamais le committer ni le publier.

**Vérifier une sauvegarde, sur un poste et non sur la VM** : la restaurer
dans une pile séparée, vide, nommée `restauration`. Le dossier courant
contient `docker-compose.prod.yml`, un `.env` rempli et la sauvegarde.

```bash
docker compose -p restauration -f docker-compose.prod.yml up -d --wait mysql
docker compose -p restauration -f docker-compose.prod.yml exec -T mysql sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysql -u$MYSQL_USER $MYSQL_DATABASE' < sauvegarde.sql
docker compose -p restauration -f docker-compose.prod.yml exec -T mysql sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysql -t -u$MYSQL_USER $MYSQL_DATABASE -e "SELECT COUNT(*), MAX(created_at) FROM recommendation_session"'
docker compose -p restauration -f docker-compose.prod.yml down -v
```

Le nombre de sessions et la dernière date doivent être ceux de la base
d'origine. La dernière commande efface la pile d'essai et sa base (`-v`) :
ne jamais la lancer sur la VM, elle peut y effacer la base du site.

**Restaurer la base du site**, sur la VM, remplace tout son contenu par
celui du fichier. Arrêter le catalogue le temps de l'opération :

```bash
docker compose -f docker-compose.prod.yml stop catalog-service
docker compose -f docker-compose.prod.yml exec -T mysql sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysql -u$MYSQL_USER $MYSQL_DATABASE' < sauvegarde.sql
docker compose -f docker-compose.prod.yml up -d
```

## Tests

Pour les deux services Java, seul le JDK 21 est nécessaire : le Maven Wrapper télécharge automatiquement la bonne version de Maven.

```bash
cd recommendation-service && ./mvnw test   # Linux / macOS
cd catalog-service        && ./mvnw test
```

Sous Windows (PowerShell) : `.\mvnw.cmd test` dans chaque service.

`recommendation-service` se teste sans base de données ni serveur : le
moteur ne dépend que d'interfaces. `catalog-service` demande Docker
(Docker Desktop sous Windows) : Testcontainers y démarre un vrai
MySQL 8.4 et un vrai MongoDB 7, le temps des tests.

Les mêmes tests d'intégration tournent sur les deux bases (NF-03) :
`ContratAdaptateursCatalogue` les déclare une seule fois,
`JpaRepositoryAdaptersIntegrationTest` les joue en profil `mysql` et
`MongoRepositoryAdaptersIntegrationTest` en profil `mongo`, jusqu'à la
réponse JSON de l'API, comparée aux fichiers de
`src/test/resources/attendu/`. La CI les exécute à chaque pull request
(job `test-catalog`).

Une migration qui change le catalogue met à jour, dans la même pull
request, `mongo/donnees-de-reference.json` et les fichiers `attendu/`.

Le front se teste avec Node 22 (22.22.2 au minimum), sans serveur ni
navigateur :

```bash
cd web && npm ci && npm test   # Windows (PowerShell) : npm.cmd ci, puis npm.cmd test
```

Vitest joue les fichiers `web/src/*.test.js` et `*.test.jsx`. jsdom y
simule le navigateur et les réponses de l'API sont fausses : ces tests
vérifient le formulaire, pas la mise en page ni les contrastes, qui se
contrôlent dans un vrai navigateur. La CI les exécute à chaque pull
request (job `build-web`).

### Couverture (NF-05)

Le rapport JaCoCo est généré par `mvnw test` dans `recommendation-service` :
`target/site/jacoco/index.html`.

| Périmètre | Instructions | Branches |
|---|---|---|
| Moteur (`domain`) | 100 % | 100 % |
| Service complet | 99,3 % | 94,9 % |

Mesuré le 28/12/2026 avec JaCoCo 0.8.16, sur les 216 tests de
`recommendation-service`. `catalog-service` et `web` ont leurs propres tests,
sans mesure de couverture : NF-05 ne porte que sur le moteur.

## Périmètre actuel

Implémentés et exposés : le catalogue des distributions
(`GET /api/v1/distributions`), les cas d'usage du questionnaire
(`GET /api/v1/use-cases`) et le moteur de recommandation
(`POST /api/v1/recommendations`), de la base de données jusqu'à l'interface.
Le matériel peut aussi être lu dans un rapport DxDiag collé dans le formulaire
(`POST /api/v1/hardware/parse-dxdiag`, 64 Ko au maximum) ; un tutoriel, au-dessus
de la zone de collage, explique comment obtenir ce rapport.
Chaque recommandation est enregistrée de façon anonyme par `catalog-service`
(`POST /api/v1/sessions`, route interne) ; si cet enregistrement échoue, la
recommandation est rendue quand même. L'administrateur lit ces sessions avec
des requêtes SQL, sans route ni page dédiée : voir
`docs/consulter-les-sessions.md`.

Les logiciels et leurs alternatives Linux sont exposés eux aussi
(`GET /api/v1/applications` et `GET /api/v1/applications/{id}/alternatives`).
Leur disponibilité par distribution est en base, mais n'est pas affichée : ce
choix est expliqué au §6.2 du cahier des charges. L'état de chaque route est
tenu à jour au §4.3.

## Documentation

| Document | Contenu |
|---|---|
| `docs/cahier-des-charges.md` | Périmètre, architecture, choix techniques, sécurité, plan d'implémentation (§10) |
| `docs/note-technique-algorithme-et-base.md` | Conception initiale (octobre), conservée à titre historique |
| `docs/grille-de-codage.md` | Critères d'attribution des notes du catalogue |
| `docs/registre-des-attributions.md` | Chaque note du catalogue, son fait observé et sa source |
| `docs/releve-des-distributions.xlsx` | Relevé des 21 distributions examinées, état au 10/12/2026 ; le registre fait foi |
| `docs/securite.md` | Revue de sécurité : surface d'attaque, preuves des parades, limites |
| `docs/consulter-les-sessions.md` | Lire les recommandations enregistrées : commandes, lecture du bilan, limites |
| `docs/demo-bascule.md` | Déroulé de la démonstration MySQL / MongoDB pour la défense |
| `docs/mesures/nf-01.md` | Mesure du temps de réponse |
| `docs/mesures/nf-04.md` | Audits d'accessibilité et corrections |
| `docs/mesures/nf-06.md` | Robustesse du classement quand une note change d'un point |
| `docs/essais/consigne.md` | Consigne, questions et fiche de notes des essais utilisateurs |
| `docs/essais/resultats.md` | Résultats des trois essais : blocages corrigés, limites |
| `CONTRIBUTING.md` | Règles de contribution : branches, commits, pull requests |

## Licence

MIT — voir `LICENSE`.
L'icône du manchot (bandeau et onglet) vient de ProIcons, licence MIT :
voir `web/public/licences.txt`.
