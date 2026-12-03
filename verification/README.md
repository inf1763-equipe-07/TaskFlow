# Filet de sécurité

Ce dossier prouve qu'un refactoring ne change pas le comportement de TaskFlow : chaque scénario est rejoué, et sa sortie doit être identique à celle de la version `v1.0.0`.

## Contenu

| Dossier | Contenu |
|---|---|
| `scenarios/` | Les saisies au clavier d'un scénario, une par ligne (`<nom>.txt`) |
| `donnees/` | Le fichier de données de départ d'un scénario (`<nom>.txt`), au format de la v1.0.0 |
| `references/` | Ce que produit la version `v1.0.0` pour chaque scénario |

## Conditions de départ d'un scénario

Chaque scénario part d'un état connu, dans un **dossier de travail vide** :

- si `donnees/<nom>.txt` existe, il est copié dans le fichier de données avant le lancement ; sinon, le fichier de données est absent ;
- si `scenarios/<nom>.args` existe, sa ligne est passée en argument à TaskFlow (le chemin du fichier de données) ; sinon, TaskFlow utilise `Sauvegarde.txt` ;
- si `scenarios/<nom>.illisible` existe (fichier vide), le fichier de données est rendu illisible (`chmod 000`) avant le lancement.

## Références

Pour chaque scénario, `references/` contient quatre fichiers :

| Fichier | Contenu |
|---|---|
| `<nom>.txt` | Sortie standard (`stdout`) |
| `<nom>.err` | Sortie d'erreur (`stderr`) |
| `<nom>.code` | Code de sortie du programme |
| `<nom>.donnees` | Contenu du fichier de données à la fin du scénario (absent si le fichier n'existe pas) |

Un refactoring doit laisser ces quatre fichiers identiques : `diff` ne doit rien afficher.

Une PR de refactoring ne modifie jamais une référence. Si une référence doit changer, c'est la correction d'une anomalie : elle passe par sa propre Issue, une branche `fix/…` et sa propre PR, qui explique le changement.

## Scénarios

| Scénario | Ce qu'il vérifie | Départ |
|---|---|---|
| `demarrage-01-fichier-absent` | Création du fichier de données, liste vide | Aucun fichier |
| `demarrage-02-fichier-exemple` | Rechargement des tâches (identifiants, échéance vide, statuts) | Fichier d'exemple |
| `demarrage-03-ligne-mal-formee` | Lignes ignorées (champ manquant, priorité inconnue, date impossible, ligne vide), titre contenant `;` | Fichier abîmé |
| `demarrage-04-dossier-absent` | Création du dossier puis du fichier | Argument `nouveau-dossier/Sauvegarde.txt` |
| `demarrage-05-fichier-illisible` | Message d'erreur et arrêt avec le code 1 | Fichier d'exemple illisible |
| `persistance-01-sauvegarde` | Ajout de deux tâches puis sauvegarde : format du fichier écrit | Fichier d'exemple |
| `echeance-01-definir` | Définir une échéance sur une tâche qui n'en a pas, puis sauvegarder | Fichier d'exemple |
| `echeance-02-modifier` | Modifier une échéance existante, puis sauvegarder | Fichier d'exemple |
| `echeance-03-retirer` | Retirer une échéance, puis sauvegarder | Fichier d'exemple |
| `echeance-04-annuler` | Annuler (choix 0) : aucune modification | Fichier d'exemple |
| `echeance-05-date-invalide` | Date impossible (2026-02-30), mauvais format (20-11-2026), saisie vide : échéance inchangée | Fichier d'exemple |
| `echeance-06-identifiant-invalide` | Identifiant inconnu (99), non numérique (abc), nul (0) et négatif (-3) | Fichier d'exemple |
| `echeance-07-action-invalide` | Action inconnue (9) | Fichier d'exemple |
| `compatibilite-01-aller-retour` | Fichier créé par la v1.0.0 (3 priorités, 2 statuts, échéance présente ou absente, accents, titre contenant `;`) rechargé puis sauvegardé : fichier final identique | Fichier v1.0.0 |
| `compatibilite-02-fichier-vide` | Fichier existant de 0 octet, comme celui que crée la v1.0.0 au premier démarrage : liste vide, fichier inchangé | Fichier vide |
| `ajout-01-erreurs` | Titre vide et composé d'espaces, priorité invalide puis corrigée, date impossible puis corrigée, ajout réussi, second ajout annulé avec 0 | Fichier d'exemple |
| `priorite-01-modifier` | Modifier la priorité de deux tâches (Élevée, Basse), puis sauvegarder | Fichier d'exemple |
| `priorite-02-erreurs` | Priorité invalide refusée, identifiant inconnu (99) et non numérique (abc) | Fichier d'exemple |
| `statut-01-terminer` | Terminer une tâche, puis « déjà terminée » au second essai, puis sauvegarder | Fichier d'exemple |
| `statut-02-identifiant-invalide` | Identifiant inconnu (99) et non numérique (abc) au moment de terminer | Fichier d'exemple |

## Limites connues

- Les références ont été produites avec Java 21 sous Linux. Certains messages de `stderr` viennent de Java lui-même (par exemple `Text '2026-02-30' could not be parsed…`) et peuvent varier avec une autre version de Java.
- Le scénario `demarrage-05-fichier-illisible` ne fonctionne pas avec l'utilisateur `root`, qui peut toujours lire un fichier.

## Rejouer les scénarios

`verification/rejouer.sh` rejoue tous les scénarios et compare les quatre références. Il se lance depuis n'importe quel dossier (Git Bash sous Windows) :

| Commande | Programme testé |
|---|---|
| `verification/rejouer.sh` | Les sources de `src/` (ou `src/main/java/`), compilées avec `javac --release 21` |
| `verification/rejouer.sh --classes <dossier>` | Des classes déjà compilées, par exemple `out` |
| `verification/rejouer.sh --jar <fichier>.jar` | Le JAR exécutable produit par Maven |

Chaque scénario s'exécute dans un dossier temporaire vide, supprimé à la fin. Le script affiche `OK`, `KO` (avec le `diff` de chaque sortie qui diffère) ou `IGNORÉ`, puis un bilan. Il se termine avec le code 0 si aucun scénario n'est `KO`, 1 sinon, et 2 en cas d'erreur d'utilisation ou de compilation.

Quand le code utilisera des bibliothèques (SLF4J, Apache POI), `javac` seul ne pourra plus le compiler : construire le JAR avec `./mvnw clean package`, puis utiliser `--jar`.

### Sous Windows

- Git peut extraire les fichiers avec des fins de ligne `\r\n` (`core.autocrlf=true`), et Java écrit `\r\n` sous Windows. Le script retire les `\r` des fichiers d'entrée et ignore les fins de ligne dans les comparaisons (`diff --strip-trailing-cr`) : une différence qui ne porte que sur les fins de ligne n'est donc pas détectée.
- Java est lancé avec `-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8`. Sans ces options, les messages accentués de `stderr` (par exemple « Ligne 2 ignorée ») ne sont pas écrits en UTF-8 sous Windows et ne correspondent pas aux références.
- `chmod 000` n'empêche pas la lecture d'un fichier sous Windows, comme avec l'utilisateur `root` sous Linux. Un scénario `<nom>.illisible` est alors signalé `IGNORÉ` plutôt que compté comme réussi : `demarrage-05-fichier-illisible` ne se vérifie que sous Linux ou macOS, avec un utilisateur ordinaire.
