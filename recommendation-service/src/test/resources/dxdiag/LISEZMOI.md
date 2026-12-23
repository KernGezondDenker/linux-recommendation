# Rapports DxDiag de test

- `reel-*.txt` : trois rapports **réels**, produits par DxDiag sur trois PC de
  l'équipe, puis anonymisés (tâche #81).
- `exemple-*.txt` : rapports **synthétiques**, écrits à la main. Ils couvrent des
  cas que les rapports réels ne montrent pas (Windows 32 bits, pilote générique).

## Ce qui a été changé dans les rapports réels

- Supprimés : le nom du PC (`Machine name`), l'identifiant de la machine
  (`Machine Id`) et tout ce qui suit la section `Disk & DVD/CD-ROM Drives`.
- Remplacés : la date du rapport, et par `(retire)` les identifiants propres à un
  appareil (`SymbolicLink`, `ContainerId`, `Parent`, un numéro de modèle du
  portable).
- Convertis de Windows-1252 en UTF-8, comme un texte collé dans le navigateur, et
  débarrassés des espaces en fin de ligne.

Aucune valeur lue par `DxDiagParser` n'a été modifiée.

## Ajouter un rapport réel

Faire les mêmes changements, nommer le fichier `reel-*.txt`, puis ajouter une
ligne dans `DxDiagRapportsReelsTest`. Un test refuse le nom du PC, son
identifiant et les chemins `C:\Users\...`.
