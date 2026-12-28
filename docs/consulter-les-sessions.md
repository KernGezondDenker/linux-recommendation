# Consulter les recommandations générées

Mode d'emploi pour l'administrateur (US-08, Taiga #133) : lire les
sessions enregistrées par `catalog-service`, afin de savoir ce que le
moteur recommande et de repérer les notes à revoir.

**En bref.** Aucune page ni aucune route ne montre les sessions.
L'administrateur lance l'un des deux fichiers SQL de
`catalog-service/requetes/` dans le conteneur MySQL. Il lui faut un accès
à la machine : c'est cet accès qui protège les données.

| Fichier | Ce qu'il donne |
|---|---|
| `bilan-sessions.sql` | Quatre tableaux à l'écran : volume, distributions classées premières, détail par usage, détail par niveau |
| `export-sessions.sql` | Une ligne par session, à ouvrir dans un tableur |

## Le choix

Le projet exclut toute authentification (cahier §7.1). Il fallait donc un
moyen de lire les sessions qui n'en demande pas, sans les montrer à tout
le monde.

| Mode | Avantage | Inconvénient | Verdict |
|---|---|---|---|
| Route `GET /api/v1/sessions` relayée par nginx | Lisible dans un navigateur | Publique, faute d'authentification | Écarté |
| La même route, non relayée par nginx | Rien d'exposé sur Internet | Demande déjà un accès à la machine, donc aucun gain sur une requête SQL ; du code à écrire pour deux bases ; une ligne de nginx suffirait à la rendre publique | Écarté |
| Outil d'administration (phpMyAdmin, Adminer) | Confortable | Un conteneur, une page de connexion et un port de plus à protéger | Écarté |
| **Requêtes SQL documentées** | Aucun port, aucune route, aucun code en production | Demande un terminal | **Retenu** |

L'accès repose sur une protection qui existe déjà : la clé SSH de la VM.
La clé de la CI ne convient pas, elle ne peut lancer que le déploiement.

## Lancer les requêtes

Depuis la racine du dépôt, dans **Git Bash**. PowerShell ne connaît pas la
redirection `<`.

### Sur son poste

La pile doit être démarrée (`docker compose up -d`).

```bash
# le bilan, à l'écran
docker compose exec -T mysql sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysql -t -u$MYSQL_USER $MYSQL_DATABASE' < catalog-service/requetes/bilan-sessions.sql

# l'export, dans un fichier hors du dépôt
docker compose exec -T mysql sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysql -u$MYSQL_USER $MYSQL_DATABASE' < catalog-service/requetes/export-sessions.sql > ../sessions.tsv
```

Le mot de passe n'est pas à taper : `$MYSQL_PASSWORD` est lu dans le
conteneur.

### En production

La même commande, envoyée par SSH. Le fichier SQL reste sur le poste et
rien n'est à installer sur la VM. Remplacer `<utilisateur>` et
`<adresse-de-la-VM>`.

```bash
# le bilan
ssh <utilisateur>@<adresse-de-la-VM> "docker compose -f linuxreco/docker-compose.prod.yml exec -T mysql sh -c 'MYSQL_PWD=\$MYSQL_PASSWORD mysql -t -u\$MYSQL_USER \$MYSQL_DATABASE'" < catalog-service/requetes/bilan-sessions.sql

# l'export
ssh <utilisateur>@<adresse-de-la-VM> "docker compose -f linuxreco/docker-compose.prod.yml exec -T mysql sh -c 'MYSQL_PWD=\$MYSQL_PASSWORD mysql -u\$MYSQL_USER \$MYSQL_DATABASE'" < catalog-service/requetes/export-sessions.sql > ../sessions.tsv
```

Les `\` devant les `$` sont nécessaires : sans eux, le poste remplacerait
les variables par du vide avant l'envoi.

`sessions.tsv` est un texte dont les colonnes sont séparées par des
tabulations. LibreOffice Calc et Excel l'ouvrent en choisissant ce
séparateur.

### En profil mongo

La production n'utilise que MySQL. Pour vérifier, pendant la
démonstration de la bascule, que les sessions arrivent bien dans MongoDB,
voici les cinq dernières :

```bash
docker compose exec -T mongo sh -c 'mongosh --quiet -u $MONGO_INITDB_ROOT_USERNAME -p $MONGO_INITDB_ROOT_PASSWORD --authenticationDatabase admin linux_distro_reco --eval "db.recommendation_sessions.find().sort({createdAt: -1}).limit(5)"'
```

## Lire le bilan

Exemple du deuxième tableau, raccourci, avec des sessions inventées :

```
+--------------------+---------------+-------------+
| distribution       | fois_premiere | pourcentage |
+--------------------+---------------+-------------+
| Xubuntu            |            22 |        33.8 |
| Manjaro            |            14 |        21.5 |
| ...                |               |             |
| antiX              |             0 |         0.0 |
+--------------------+---------------+-------------+
```

- **Une distribution à 0** n'est jamais classée première. Ce n'est pas
  forcément une erreur : peu de visiteurs ont une machine 32 bits, donc
  antiX sort rarement. Si son public est bien passé sur le site, ses notes
  sont à relire dans le registre des attributions.
- **Une distribution très loin devant** peut révéler une note trop
  généreuse, ou un public homogène. Le détail par usage et par niveau
  permet de trancher.
- **Avant de changer une note**, trouver un fait et une source (grille de
  codage) : les sessions signalent où regarder, elles ne justifient pas
  une valeur. Après le changement, avancer la date `@depuis` dans
  `bilan-sessions.sql`.

## Limites

- **Seule la première distribution est enregistrée.** Une distribution
  souvent deuxième affiche 0, comme une distribution jamais proposée.
- **La version du moteur n'est pas enregistrée.** Deux sessions séparées
  par un changement de notes ne se comparent pas : c'est le rôle de la
  date `@depuis`.
- **Les essais de l'équipe comptent comme des visites.** Le bilan
  commence le 26/12/2026 à 23:25 UTC (`@depuis`) : il écarte la mesure
  NF-01 du 24/12/2026 et les sessions calculées avec les anciennes notes
  de CachyOS. L'export, lui, les contient.
- **Une session n'est pas un visiteur.** Deux essais de la même personne
  donnent deux sessions que rien ne relie, par choix (RG-05).
- **Le compte MySQL utilisé peut écrire** : c'est celui de l'application.
  Chaque fichier commence donc par interdire toute écriture à sa
  connexion. Un compte limité à la lecture serait plus sûr.
- **L'export ne se publie pas.** Il ne contient aucune donnée nominative,
  mais ses dates, à la seconde près, pourraient être rapprochées du
  journal d'erreurs de nginx, qui garde l'adresse IP (`docs/securite.md`).
