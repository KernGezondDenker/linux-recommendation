# Sécurité de LinuxRecommendation

Ce document rend compte de la revue de sécurité du projet (US #145). Le
cahier des charges (§7) annonce les parades ; ici, chacune est vérifiée
dans le code ou sur la pile en marche.

## Vérification des risques du §7.2

Revue du 21/12/2026, sur la branche `main` au commit `186de1c`, plus les
corrections des tâches #146 et #147. La pile de production a été lancée
en local avec les images publiées (`catalog` 0.6.0, `recommendation`
0.1.3, `web` 0.3.0) pour les lignes marquées « mesuré ». La VM et les
réglages du compte GitHub n'ont pas été inspectés : ce qui les concerne
vient du README et du cahier (§9.3).

La tâche Taiga annonce dix risques ; le tableau du cahier en compte onze,
tous repris ici.

| # | Risque | Verdict | Preuve |
|---|---|---|---|
| 1 | Injection SQL | Traité | Deux requêtes écrites à la main dans tout le dépôt : `SpringDataDistributionRepository` (constante, sans paramètre) et `SpringDataApplicationRepository` (paramètre nommé `:applicationId`). Aucune route de `catalog-service` ne lit de paramètre |
| 2 | Injection XSS | Traité | `git grep dangerouslySetInnerHTML -- web` ne trouve rien ; tout l'affichage de `App.jsx` passe par React, qui échappe le texte |
| 3 | Valeurs d'entrée aberrantes | **Corrigé (#146)** | `RecommendationController.Request` et `SecuriteHttpTest` : chaque borne, un cran trop loin, répond 400 sans appel au catalogue |
| 4 | Déni de service par charge utile (DxDiag) | **Sans objet** | La route `parse-dxdiag` n'existe pas : la parade de 64 Ko est prévue, pas écrite. Aujourd'hui, nginx refuse tout corps de plus de 1 Mo, sa valeur par défaut (mesuré : 413 pour 21 Mo) |
| 5 | Fuite de secrets | **Corrigé (#147)** | Scan de l'historique ci-dessous ; aucun mot de passe par défaut dans les deux fichiers Compose ; `.env` exclu par `.gitignore` |
| 6 | Requêtes inter-origines | Traité | `CorsConfig` nomme une seule origine ; `SecuriteHttpTest` : le front est accepté, une autre origine reçoit 403 |
| 7 | Exposition de la base | Traité | Aucun `ports:` pour `mysql` ni `mongo`. Mesuré depuis l'hôte : 3306 et 27017 fermés ; en production, 80 est le seul port ouvert de la pile |
| 8 | Privilèges en conteneur | Traité | `USER app` dans les Dockerfiles Java, image `nginx-unprivileged` pour le web. Mesuré : Java sous l'uid 100, nginx sous 101, `mysqld` sous 999, aucun sous root ; ni `javac` ni `mvn` dans l'image Java |
| 9 | Dépendances vulnérables | Traité | `dependency-review.yml` bloque une pull request qui ajoute une faille `high` ou `critical`. `npm audit` du 21/12 sur le front : aucune faille |
| 10 | Divulgation par messages d'erreur | **Corrigé (#146)** | `GestionnaireErreurs` dans les deux services ; `GestionnaireErreursTest` et `SecuriteHttpTest` : le message de l'exception n'atteint jamais le client |
| 11 | Ports d'administration | Traité | `include: health` dans les deux `application.yml`. Mesuré sur `recommendation-service` : `/actuator/env`, `/beans` et `/heapdump` répondent 404 |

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

Scan du 21/12/2026 avec gitleaks 8.30.0, sur les 305 commits du dépôt :
`main` et les branches des cent pull requests, que GitHub conserve après
suppression. Résultat : `no leaks found`. Un faux secret placé dans un
dépôt d'essai a bien été détecté, ce qui confirme que l'outil fonctionne.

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
