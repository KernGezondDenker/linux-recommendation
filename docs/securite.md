# Sécurité de LinuxRecommendation

Ce document rend compte de la revue de sécurité du projet (US #145). Le
cahier des charges (§7) annonce les parades ; ici, chacune est vérifiée
dans le code ou sur la pile en marche.

**En bref.** L'application n'a pas de compte, ne demande aucune donnée personnelle, et sa
seule écriture en base est une trace anonyme de chaque recommandation
(US #129) : sa surface d'attaque est petite. Les onze
risques du §7.2 ont été vérifiés. Trois demandaient une correction, faite
pendant la revue ; un quatrième, lié au rapport DxDiag, a été traité avec
l'arrivée de cette route (#80). La principale limite
restante est l'absence de HTTPS.

## Surface d'attaque

En production, trois entrées sont accessibles depuis Internet.

| Entrée | Qui peut l'atteindre | Ce qui la protège |
|---|---|---|
| Port 80 : le site et l'API, servis par nginx | Tout le monde | nginx ne relaie que `/api/`, `/api/v1/use-cases`, `/api/v1/distributions`, `/api/v1/applications` et `/actuator/health` ; les autres conteneurs n'ont aucun port publié ; le débit vers ces adresses est limité par adresse IP (#252) |
| Port 22 : SSH sur la VM | Tout le monde | Authentification par clé ; la clé de la CI ne peut lancer que `deployer-linuxreco` |
| La chaîne de publication : GitHub, puis Docker Hub, puis la VM | Les deux membres de l'équipe | Pull request relue par l'autre membre, secrets GitHub, tests avant publication |

Un visiteur envoie deux choses : le formulaire, reçu par
`POST /api/v1/recommendations`, et, s'il le souhaite, un rapport DxDiag,
reçu par `POST /api/v1/hardware/parse-dxdiag` (US #78). Le rapport n'est
jamais enregistré (RG-04). Les réponses du formulaire le sont depuis la
US #129, sans rien qui identifie le visiteur (RG-05) : `SessionController`
n'accepte qu'une liste fermée de champs bornés, et `SessionService` ne garde
que les cas d'usage connus du catalogue. nginx ne relaie pas
`POST /api/v1/sessions` vers `catalog-service` : le navigateur ne peut pas
appeler cette route directement. Aucune route ne relit les sessions :
l'administrateur passe par SSH et des requêtes SQL (US-08,
`docs/consulter-les-sessions.md`), ce qui n'ajoute aucune entrée au tableau.

## Vérification des risques du §7.2

Revue du 21/12/2026, sur la branche `main` au commit `186de1c`, plus les
corrections des tâches #146 et #147. La pile de production a été lancée
en local avec les images publiées (`catalog` 0.6.0, `recommendation`
0.1.3, `web` 0.3.0) pour les lignes marquées « mesuré ». La VM et les
réglages du compte GitHub n'ont pas été inspectés : ce qui les concerne
vient du README et du cahier (§9.3).

**Contrôle refait le 28/12/2026 sur la version livrée**, la 1.0.0 des trois
composants, avant la remise (#154). Les mesures du tableau ci-dessous ont
été rejouées en local avec les images publiées : mêmes résultats.

La tâche Taiga annonce dix risques ; le tableau du cahier en compte onze,
tous repris ici.

| # | Risque | Verdict | Preuve |
|---|---|---|---|
| 1 | Injection SQL | Traité | Deux requêtes écrites à la main dans le code Java : `SpringDataDistributionRepository` (constante, sans paramètre) et `SpringDataApplicationRepository` (paramètre nommé `:applicationId`). `GET /api/v1/applications/{id}/alternatives` (#126) ne reçoit qu'un identifiant, converti en `Long` : tout autre texte répond 400 (`ApplicationControllerTest`). Seule route de `catalog-service` à recevoir un corps de requête, `POST /api/v1/sessions` (#130) le valide par `@Valid` et l'enregistre par le `save()` de Spring Data, sans requête écrite à la main |
| 2 | Injection XSS | Traité | `git grep dangerouslySetInnerHTML -- web` ne trouve rien ; tout l'affichage passe par React, qui échappe le texte. React 18 ne bloque pas une adresse `javascript:` dans un lien : ceux du bas de page sont écrits dans le code, ceux de la fiche viennent des migrations, jamais d'un visiteur, et `ContratAdaptateursCatalogue` exige qu'ils commencent par `https://` |
| 3 | Valeurs d'entrée aberrantes | **Corrigé (#146)** | `RecommendationController.Request` et `SecuriteHttpTest` : chaque borne, un cran trop loin, répond 400 sans appel au catalogue |
| 4 | Déni de service par charge utile (DxDiag) | **Traité (#80)** | Sans objet lors de la revue, la route n'existant pas. Depuis : `HardwareController` lit au plus 64 Ko et un octet, et `nginx.conf` applique la même limite. `HardwareControllerTest` : 64 Ko acceptés, 65 Ko refusés par un 413, texte du rapport absent des journaux (RG-04). Le front n'envoie que les lignes utiles (`web/src/dxdiag.js`) : le nom du PC ne quitte pas le navigateur |
| 5 | Fuite de secrets | **Corrigé (#147)** | Scan de l'historique ci-dessous ; aucun mot de passe par défaut dans les deux fichiers Compose ; `.env` exclu par `.gitignore` |
| 6 | Requêtes inter-origines | Traité | `CorsConfig` nomme une seule origine ; `SecuriteHttpTest` : le front est accepté, une autre origine reçoit 403 |
| 7 | Exposition de la base | Traité | Aucun `ports:` pour `mysql` ni `mongo`. Mesuré depuis l'hôte : 3306 et 27017 fermés ; en production, 80 est le seul port ouvert de la pile |
| 8 | Privilèges en conteneur | Traité | `USER app` dans les Dockerfiles Java, image `nginx-unprivileged` pour le web. Mesuré : Java sous l'uid 100, nginx sous 101, `mysqld` sous 999, aucun sous root ; ni `javac` ni `mvn` dans l'image Java |
| 9 | Dépendances vulnérables | Traité | `dependency-review.yml` bloque une pull request qui ajoute une faille `high` ou `critical`. `npm audit` du 28/12 sur le front : aucune faille |
| 10 | Divulgation par messages d'erreur | **Corrigé (#146)** | `GestionnaireErreurs` dans les deux services ; `GestionnaireErreursTest` et `SecuriteHttpTest` : le message de l'exception n'atteint jamais le client |
| 11 | Ports d'administration | Traité | `include: health` dans les deux `application.yml`. Mesuré sur les deux services : `/actuator/env`, `/beans` et `/heapdump` répondent 404 |

### Écarts trouvés et corrigés

**`recommendation-service` n'avait pas de gestionnaire d'erreurs.** Le
§7.2 l'annonçait, mais seul `catalog-service` l'avait. Rien ne fuitait,
car Spring Boot masque déjà le détail ; la protection tenait toutefois à
un réglage par défaut que personne n'avait vérifié, et les réponses
n'étaient pas au format `ProblemDetail`.

**La liste des usages n'était pas bornée.** Appelé directement, le
service acceptait 1,5 million de codes (21 Mo) et répondait 200 ; un
usage `null` provoquait une erreur 500. La liste est maintenant limitée à
50 codes de 30 caractères, et ces deux cas répondent 400.

### Scan des secrets

Scan du 28/12/2026 avec gitleaks 8.30.0 : 595 commits analysés, sur `main`
et les branches des 180 pull requests, que GitHub conserve après
suppression. Résultat : `no leaks found`, comme le 21/12/2026 sur les 305
premiers commits. Un faux secret placé dans un dépôt d'essai a bien été
détecté, ce qui confirme que l'outil fonctionne.

Pour le refaire, sur un clone complet :

```bash
git fetch origin '+refs/pull/*/head:refs/remotes/pr/*'
gitleaks git --redact --log-opts="--all -m" .
```

gitleaks ne signale pas les mots de passe trop simples. Une recherche
manuelle a donc complété le scan : les seules valeurs trouvées sont les
anciens défauts de développement de `docker-compose.yml` (retirés, voir
#147) et `changeme`, valeur de repli dans `application.yml` de
`catalog-service`, qu'aucun fichier Compose n'utilise.

## Parades hors du tableau §7.2

- **Clé de déploiement bridée.** Dans `authorized_keys`, `restrict` et
  `command=` imposent `deploiement/deployer-linuxreco.sh`. Le script
  n'accepte qu'un service de sa liste et une version `x.y.z` : une clé
  volée permet au pire de redéployer une version déjà publiée.
- **Droits minimaux dans la CI.** Le jeton Docker Hub n'est transmis qu'à
  `publish.yml`, et la clé SSH n'est lisible que depuis l'environment
  `production`, limité à `main`.
- **Débit limité (#252).** nginx accepte 10 requêtes par seconde et par
  adresse IP vers les services Java, avec une réserve de 100, puis répond
  429. La réserve couvre une classe de 30 personnes derrière une même
  adresse : mesuré en local, 30 pages ouvertes puis 30 formulaires envoyés
  ensemble font 90 appels, sans refus. La page elle-même n'est pas comptée.
  Les refus sont dans le journal d'accès, sans adresse IP.
- **En-têtes HTTP.** nginx envoie `X-Content-Type-Options: nosniff`,
  `X-Frame-Options: DENY` et `Referrer-Policy: no-referrer`.
- **Démarrage refusé sans secret.** Les deux fichiers Compose utilisent
  `${VAR:?}` : une variable absente arrête tout, au lieu de laisser place
  à un mot de passe connu.

## Limites reconnues

Classées de la plus gênante à la moins gênante.

| Limite | Conséquence | Amélioration possible |
|---|---|---|
| **Pas de HTTPS** : le site répond en HTTP sur le port 80 | Un intermédiaire sur le réseau peut lire ou modifier les échanges. Aucun mot de passe ni donnée personnelle n'y circule, mais la page elle-même peut être altérée. Certains navigateurs affichent un avertissement avant d'ouvrir le site (#204) | Hors du projet : l'enseignant a demandé de ne pas mettre HTTPS en place. Sinon, un certificat Let's Encrypt ; le nom de domaine existe déjà (cahier §9.3) |
| **Débit limité par adresse IP seulement** (#252) | Une attaque menée depuis de nombreuses adresses peut encore saturer la VM ; à l'inverse, un très grand groupe derrière une même adresse pourrait recevoir des refus | Un service de protection placé devant la VM |
| **Sessions sans purge** : chaque recommandation ajoute une ligne en base (US #129) | La limite de débit (#252) ralentit un script sans l'arrêter : à 10 requêtes par seconde, une seule adresse peut encore ajouter 864 000 lignes par jour, donc remplir le disque et fausser les statistiques | Une purge des sessions anciennes, et une limite plus basse pour les recommandations |
| **Journal d'erreurs de nginx** : il garde l'adresse IP et l'heure des requêtes en erreur, car nginx ne permet pas de changer son format. Le journal d'accès ne note plus l'adresse IP (#249), et les refus de la limite de débit ne vont pas dans le journal d'erreurs (#252) | Un administrateur de la VM pourrait encore rapprocher une session d'une adresse IP, mais seulement pour un visiteur qui a rencontré une erreur | Arrondir la date des sessions au jour |
| **Port 22 ouvert à Internet**, et l'utilisateur de déploiement a `sudo` | Une clé d'administration volée donne toute la VM | Voir ci-dessous |
| **Sauvegarde manuelle seulement** (#255) : la commande est dans le README, rien ne la lance automatiquement | Si la VM était perdue, les sessions ajoutées depuis la dernière sauvegarde le seraient aussi | Une sauvegarde planifiée, copiée hors de la VM |
| **Pas d'alerte sur les failles futures** : `dependency-review` ne regarde que les dépendances ajoutées par une pull request, et les alertes Dependabot sont désactivées | Une faille publiée après la fusion passe inaperçue | Hors du projet : l'enseignant ne juge pas ces alertes nécessaires. Sinon, activer les seules alertes Dependabot, sans les pull requests automatiques retirées en #189 |
| **Actions GitHub fixées par étiquette** (`@v7`) et non par empreinte | Une étiquette déplacée par un attaquant changerait le code exécuté par la CI | Fixer l'empreinte complète du commit |
| **Pas de `Content-Security-Policy`** | Si une faille XSS apparaissait, le navigateur ne la limiterait pas | Un en-tête CSP dans `nginx.conf` |
| **Compte root de MongoDB** utilisé par `catalog-service` | Droits plus larges que nécessaire ; en développement seulement, car la production ne démarre pas MongoDB | Un compte limité à `linux_distro_reco` |
| **Ports 8081 et 8082 publiés en développement** | Les deux services sont joignables depuis le réseau local du poste | Publier sur `127.0.0.1` |

### Le port 22 et Identity-Aware Proxy

Google Cloud propose Identity-Aware Proxy (IAP) : le pare-feu n'accepte
plus le port 22 que depuis la plage `35.235.240.0/20` de Google, et
chaque connexion exige d'abord un compte Google autorisé. Une clé volée
ne suffirait plus.

La solution est écartée pour ce projet. La CI devrait s'authentifier
auprès de Google Cloud avant chaque déploiement, ce qui ajoute une
identité et des droits à gérer dans une chaîne qui fonctionne, à quelques
jours de la remise. La commande forcée limite déjà la clé de la CI ; le
risque restant porte sur les clés d'administration des deux membres.

Référence : [Using IAP for TCP forwarding](https://docs.cloud.google.com/iap/docs/using-tcp-forwarding).
