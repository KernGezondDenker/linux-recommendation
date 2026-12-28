# Démonstration : changer de base sans toucher à l'application

Déroulé de la démonstration prévue au §5.3 du cahier des charges
(exigence NF-03, Taiga #144). Le script `docs/demo-bascule.ps1` fait
tourner la même application sur MySQL, puis sur MongoDB, et compare les
réponses.

**Ce qu'on démontre :** la base de données est interchangeable. On change
une variable d'environnement, sans recompiler et sans modifier une ligne
de code.

## Avant la défense

La veille, avec une connexion internet :

- [ ] `git checkout main`, `git pull`, puis `git status` : rien à committer
- [ ] Le fichier `.env` existe à la racine, avec ses trois mots de passe
      (README, « Démarrage ») : sans lui, la pile refuse de démarrer
- [ ] `docker compose up -d --build` : construit les images. C'est la seule
      étape longue (environ 2 minutes si les dépendances sont à
      télécharger), elle ne doit pas avoir lieu devant le jury
- [ ] Une répétition complète, notée dans le tableau en bas de page

Le jour même, avant d'entrer :

- [ ] Docker Desktop est lancé (« Engine running »)
- [ ] `docker compose up -d` : la pile est démarrée, en profil mysql
- [ ] Un terminal PowerShell est ouvert à la racine du dépôt, en gros
      caractères
- [ ] Un navigateur est ouvert sur http://localhost:5173

## Le déroulé

```powershell
powershell -ExecutionPolicy Bypass -File .\docs\demo-bascule.ps1
```

| Étape | À l'écran | À dire |
|---|---|---|
| 1. MySQL | `profil actif annonce par Spring : mysql` | « L'application tourne sur MySQL, une base relationnelle. Le script relève trois réponses de l'API : le catalogue, les cas d'usage et une recommandation. » |
| 2. Bascule | seul `catalog-service` est recréé, les autres conteneurs restent en marche | « Je change une seule variable d'environnement. L'image est la même : rien n'est recompilé. » |
| 3. MongoDB | `profil actif annonce par Spring : mongo` | « Ce n'est pas le script qui l'affirme : ce profil est lu dans les logs du service. » |
| 4. Comparaison | trois lignes vertes, puis la durée | « Toutes les valeurs sont comparées une par une, aucune différence. » (le script en affiche le nombre) |
| 5. Le site | la page web, pendant la pause du script | « Voici le site complet, qui lit maintenant MongoDB. » |
| 6. Retour | touche Entrée, puis `Retour au profil mysql.` | « La pile revient à son état habituel, même si une étape avait échoué. » |

À l'étape 5, recharger la page puis saisir le profil comparé par le
script : 8 Go de mémoire, 256 Go de stockage, processeur à 3 GHz et
4 cœurs, carte NVIDIA, niveau débutant, usages bureautique et scolaire,
système léger. Résultat attendu : Xubuntu (88), Zorin OS Education (80),
Ubuntu (72).

**Preuve supplémentaire (facultative) : éteindre MySQL.** Pendant la pause
du script, dans un second terminal ouvert à la racine du dépôt :

```powershell
docker compose stop mysql
docker compose ps
```

`mysql` n'est plus dans la liste. Le site répond toujours : ses données
viennent donc de MongoDB. La touche Entrée, dans le premier terminal,
redémarre MySQL.

Pour montrer que rien n'a été modifié, `git status` répond toujours
« nothing to commit ».

## Questions probables

**Pourquoi est-ce possible ?** Le code métier ne connaît que des
interfaces (les *ports*). Chaque base a son *adaptateur*, et le profil
Spring choisit lequel est chargé au démarrage.

**D'où viennent les données de MongoDB ?** Elles ne sont pas copiées
depuis MySQL. MySQL est rempli par les migrations Flyway, MongoDB par
`mongo/donnees-de-reference.json`, chargé au démarrage. Un test vérifie
que les deux sources concordent.

**Pourquoi ne pas comparer directement les deux textes JSON ?** Les deux
bases rendent les clés de `useCaseWeights` dans un ordre différent, ce qui
ne change rien au sens. Le script compare donc les valeurs.

**Est-ce vérifié en dehors de cette démonstration ?** Oui, à chaque pull
request : le job `test-catalog` de la CI joue les mêmes tests sur les deux
bases.

## En cas de problème

| Symptôme | Que faire |
|---|---|
| `docker compose a echoue` | Vérifier que Docker Desktop est lancé, puis relancer le script |
| `... ne repond pas apres 90 s` | `docker compose logs catalog-service`, puis relancer le script |
| Un port est déjà utilisé (5173, 8081 ou 8082) | Fermer le programme qui l'occupe, souvent un service lancé depuis l'IDE |
| La démonstration est impossible sur ce poste | Montrer sur GitHub le dernier passage du job `test-catalog`, étape « Lancer les tests (profils mysql et mongo) » : c'est la même preuve, automatisée |

## Répétitions

Objectif : moins de 5 minutes. La durée est celle qu'affiche le script,
sans la pause sur le site.

| Date | Départ | Durée | Remarque |
|---|---|---|---|
| 21/12/2026 | pile déjà démarrée | 16 s | trois réponses identiques |
| 29/12/2026 | pile reconstruite depuis `main` (1.0.0), déjà démarrée | 11 s | deux passages, trois réponses identiques à chaque fois |
