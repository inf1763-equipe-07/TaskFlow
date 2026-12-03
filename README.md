# TaskFlow

Application Java en console pour gérer une liste de tâches. Projet de l'équipe 07, cours INF1763 (UQO), automne 2026, mini-projets 1 et 2 (version 1.1.0).

## Équipe

| Nom | Rôle | Domaine |
|---|---|---|
| Émilien Thibert | Product Owner | E — Chargement |
| Sofiane Khider | Scrum Master | A — Ajout |
| Ahmed Boussayri | Intégrateur | B — Consultation et modification |
| Marc-Raphaël Chehab | Responsable qualité et tests | C — Échéances |
| Mathieu Pagé | Responsable de la documentation | D — Sauvegarde |

## Fonctionnalités

- ajouter une tâche avec un titre obligatoire ;
- choisir sa priorité : Basse, Normale ou Élevée (Normale par défaut) ;
- lui donner une échéance facultative dès sa création ;
- afficher la liste des tâches ;
- marquer une tâche comme terminée ;
- modifier la priorité d'une tâche existante ;
- attribuer, modifier ou retirer l'échéance d'une tâche existante ;
- sauvegarder les tâches dans un fichier ;
- signaler un échec de sauvegarde, sans jamais annoncer une fausse réussite ;
- recharger les tâches au démarrage ;
- exporter les tâches dans un classeur Excel (en cours d'intégration, voir Export Excel) ;
- tenir un journal de ce que fait l'application (en cours d'intégration, voir Journalisation).

## Prérequis

JDK 21. Le JDK fournit `javac`, qui compile le code, et `java`, qui lance le programme. On vérifie leur version dans un terminal avec `java -version` et `javac -version` : les deux doivent indiquer 21.

Maven n'a pas besoin d'être installé : le dépôt contient le Maven Wrapper (`mvnw`, `mvnw.cmd` et le dossier `.mvn/`). Au premier lancement, il télécharge Maven 3.9.16 depuis Maven Central, ce qui demande une connexion Internet.

## Compiler et lancer

Les commandes se lancent depuis la racine du dépôt, avec le JDK 21 installé (voir Prérequis).

Linux, macOS ou Git Bash :

```
./mvnw clean package
java -jar target/taskflow-1.1.0-SNAPSHOT-all.jar
```

PowerShell :

```
.\mvnw.cmd clean package
java -jar target\taskflow-1.1.0-SNAPSHOT-all.jar
```

`./mvnw clean package` produit deux JAR dans `target/` : `taskflow-<version>.jar` (nos classes seulement) et **`taskflow-<version>-all.jar`**, le JAR exécutable, qui contient aussi toutes les bibliothèques. C'est lui qu'on lance, et lui seul suffit sur un poste qui n'a que Java 21. À la livraison, la version passe de `1.1.0-SNAPSHOT` à `1.1.0` : le fichier s'appelle alors `taskflow-1.1.0-all.jar`.

Deux options peuvent s'ajouter au lancement, seules ou ensemble :

- `--demo` démarre avec deux tâches de test, les mêmes que dans `donnees-test/exemple.txt`, sans lire le fichier de données ;
- un chemin, par exemple `java -jar target/taskflow-1.1.0-SNAPSHOT-all.jar essai.txt`, lit et sauvegarde ce fichier au lieu de `Sauvegarde.txt`.

Remarques :

- Le menu s'affiche : on choisit une entrée par son numéro, et `0` quitte. Pendant un ajout, `0` annule la saisie.
- Le programme lit et écrit en UTF-8. Le terminal doit être en UTF-8 pour que les accents s'affichent bien ; sous Windows, on l'y met avec `chcp 65001` avant de lancer.
- Le dossier `target/` contient les fichiers générés par Maven. Git l'ignore, on peut le supprimer à tout moment.

## Installer la version 1.1.0

La version 1.1.0 se télécharge depuis la [Release v1.1.0](https://github.com/inf1763-equipe-07/TaskFlow/releases/tag/v1.1.0), sous la forme d'un seul fichier JAR qui contient ses bibliothèques. Il suffit de Java 21 : on lance le JAR avec `java -jar <nom du JAR>.jar`, depuis le dossier où l'on veut garder le fichier de données (voir Fichier de données).

> **À confirmer avant publication :** la Release v1.1.0 n'est pas encore publiée. Le lien, le nom du JAR et le lancement avec seulement Java restent à vérifier sur le JAR téléchargé.

## Exemple d'utilisation

On lance le programme sans fichier `Sauvegarde.txt`, on ajoute une tâche, on la sauvegarde, puis on quitte. Le menu réapparaît après chaque action ; il n'est montré qu'une fois ici.

```
TASKFLOW — Gestion des tâches
Aucun fichier de sauvegarde trouve, un nouveau a ete cree

1. Ajouter une tâche
2. Marquer une tâche comme terminée
3. Afficher les tâches
4. Modifier la priorité d'une tâche
5. Gérer une échéance
6. Sauvegarder les tâches
0. Quitter

Votre choix : 1

AJOUTER UNE TÂCHE

Titre (0 = Annuler) : Préparer la présentation
Priorité (Basse/Normale/Élevée, Entrée = Normale, 0 = Annuler) : Élevée
Échéance (AAAA-MM-JJ, Entrée = aucune, 0 = Annuler) : 2026-11-20
Tâche ajoutée avec succès.
Identifiant : 1
Titre : Préparer la présentation
Priorité : Élevée
Échéance : 2026-11-20
Statut : À faire

Votre choix : 6
Tâches sauvegardées avec succès.

Votre choix : 0

Fermeture de TaskFlow.
Au revoir !
```

Le fichier `Sauvegarde.txt` contient alors :

```
1;ELEVEE;2026-11-20;A_FAIRE;Préparer la présentation
```

Pendant l'ajout, une saisie invalide affiche un message, puis la question est reposée. Par exemple, une date impossible comme `2026-02-30` donne « Erreur : La date indiquée n'existe pas dans le calendrier. ».

## Fichier de données

Par défaut, le fichier s'appelle `Sauvegarde.txt` et se trouve dans le **dossier depuis lequel on lance le programme**, et non dans le dossier du JAR : avec les commandes ci-dessus, c'est la racine du dépôt. Pour utiliser toujours le même fichier, quel que soit le dossier courant, on donne son chemin au lancement. Un autre chemin peut être donné au lancement (voir Compiler et lancer). Le fichier est en UTF-8, avec une ligne par tâche : `id;priorite;echeance;statut;titre`.

- Le titre est en dernier : on lit chaque ligne avec `split(";", 5)`, ce qui permet à un titre de contenir un point-virgule.
- Une échéance vide signifie « aucune échéance ».
- Les valeurs de priorité et de statut sont les noms internes (`BASSE`, `NORMALE`, `ELEVEE` ; `A_FAIRE`, `TERMINEE`).
- Les identifiants sont écrits tels quels et retrouvés au rechargement.

Exemple :

```
1;ELEVEE;2026-10-05;TERMINEE;Vérifier la sauvegarde du serveur
2;NORMALE;;A_FAIRE;Mettre à jour le guide utilisateur
```

Un fichier d'exemple, avec des données fictives, est fourni dans [`donnees-test/exemple.txt`](donnees-test/exemple.txt).

Le chemin `Sauvegarde.txt` est relatif au dossier depuis lequel on lance `java`, et non à l'emplacement du JAR. Pour retrouver toujours les mêmes tâches, on lance TaskFlow depuis le même dossier ou on donne le chemin du fichier en argument :

- `java -jar target/<nom du JAR>.jar`, lancé depuis la racine du dépôt, utilise `Sauvegarde.txt` à la racine ;
- lancé depuis `target/`, il utilise `target/Sauvegarde.txt`, que `./mvnw clean` supprime : on évite donc de lancer TaskFlow depuis `target/` ;
- `java -jar <nom du JAR>.jar /chemin/vers/Sauvegarde.txt` utilise toujours ce fichier, quel que soit le dossier de lancement.

Les fichiers créés par la version 1.0.0 sont relus et réécrits sans perte, sous Windows comme sous Linux : voir les scénarios `compatibilite-01-aller-retour` et `compatibilite-02-fichier-vide` dans `verification/`, leurs résultats dans [`docs/verification.md`](docs/verification.md) et la [revue de la PR #122](https://github.com/inf1763-equipe-07/TaskFlow/pull/122).

> **À confirmer avant publication :** l'emplacement de `Sauvegarde.txt` (dossier courant, ou chemin donné en argument) a été vérifié avec `java -cp` et `verification/rejouer.sh`, qui lance TaskFlow depuis un autre dossier que la racine, sous Windows et sous Linux (revue de la PR #122). Il reste à confirmer avec le JAR exécutable.

## Sauvegarde et rechargement

- La sauvegarde se fait sur commande, avec l'entrée 6 « Sauvegarder les tâches ». Rien n'est sauvegardé automatiquement, ni à la fermeture.
- Elle écrit toutes les tâches en mémoire, avec leurs identifiants : elle crée le fichier ou remplace tout son contenu. Les dossiers manquants du chemin sont créés si possible.
- Si l'écriture réussit, le programme affiche « Tâches sauvegardées avec succès. ».
- Si elle échoue, il affiche « Erreur : impossible de sauvegarder les tâches (…) », jamais un message de réussite. Les tâches restent en mémoire et le menu continue.

La raison de l'échec est donnée entre parenthèses :

| Raison affichée | Cause |
|---|---|
| `accès refusé à « … »` | pas le droit d'écrire dans ce fichier ou ce dossier |
| `« … » est un fichier et non un dossier` | le dossier qui doit contenir le fichier est en réalité un fichier |
| `le fichier « … » n'a pas pu être écrit` | autre erreur d'écriture, par exemple un chemin qui désigne un dossier |

Au démarrage normal, sans `--demo`, le programme lit le fichier de données :

- s'il existe, les tâches sont rechargées avec leurs identifiants, et une nouvelle tâche reçoit un identifiant plus grand que tous les autres ;
- s'il n'existe pas, le programme tente de le créer, avec ses dossiers, et démarre avec une liste vide ;
- s'il existe mais ne peut pas être lu (droit de lecture refusé), le programme affiche une erreur et s'arrête, sans modifier le fichier ;
- si certaines lignes sont mal formées (champ manquant, valeur inconnue, date ou identifiant invalide), elles sont ignorées avec le message « Ligne N ignorée », et le démarrage continue avec les tâches valides.

En mode `--demo`, le fichier n'est pas lu : une sauvegarde remplace alors son contenu par les tâches en mémoire.

## Export Excel

> **À confirmer avant publication :** l'export est en cours d'intégration (PR #106 et #104, non fusionnées). Cette section décrit le comportement de la PR #104, qui complète #106 avec la cellule vide et le message d'échec ; elle doit être revérifiée après la fusion. Dans ces PR, l'échec d'un export n'est pas encore journalisé.

L'entrée « Exporter en .xlsx » du menu écrit les tâches dans un classeur Excel :

- le programme demande une confirmation, puis le nom du fichier ; l'extension `.xlsx` est ajoutée et les caractères interdits dans un nom de fichier (`\ / : * ? " < > |`) sont retirés ;
- sans nom (Entrée), le fichier s'appelle `taches_AAAA-MM-JJ_HH-mm-ss.xlsx`, avec la date et l'heure de l'export ;
- le classeur est écrit dans le dossier `export/` du dossier de lancement, créé au besoin ;
- la feuille « Tâches » contient une ligne d'en-tête (ID, Titre, Priorité, Échéance, Statut), puis une ligne par tâche ; la priorité et le statut utilisent les noms internes (`ELEVEE`, `A_FAIRE`…) et une tâche sans échéance laisse la cellule vide ;
- avec une liste vide, le programme affiche « Aucune tâche à exporter. » et ne crée aucun fichier ;
- si l'export réussit, il affiche « Exporté vers » suivi du chemin complet du fichier ;
- si l'export échoue, par exemple parce que le fichier est déjà ouvert dans Excel sous Windows, il affiche « Exportation impossible : » suivi de la raison, sans message de réussite.

## Journalisation

> **À confirmer avant publication :** la journalisation est en cours d'intégration (PR #107, non fusionnée). Cette section décrit la configuration prévue dans cette PR et les exigences de l'énoncé. Dans la version actuelle de la PR, le journal s'affiche aussi dans la console et certains messages destinés à l'utilisateur ne sont plus affichés : à corriger avant publication.

TaskFlow tient un journal pour comprendre un problème après coup :

- il est écrit dans `logs/taskflow.log`, dans le dossier de lancement ; Git ignore le dossier `logs/` ;
- chaque jour, le journal de la veille est renommé `logs/taskflow-AAAA-MM-JJ.log` ; les 30 derniers jours sont conservés ;
- chaque ligne, en UTF-8, donne la date et l'heure, le fil d'exécution, le niveau, la classe et le message, par exemple `2026-12-03 10:15:02.418 [main] INFO  taskflow.modele.TacheService - …` ;
- `INFO` signale le démarrage, l'arrêt, les tâches chargées, les sauvegardes et les exports réussis ; `WARN`, une saisie refusée, un identifiant inconnu ou une tâche déjà terminée ; `ERROR`, un fichier illisible ou mal formé et l'échec d'une sauvegarde ou d'un export ;
- le journal contient les identifiants des tâches, jamais leur contenu complet ni de donnée personnelle ;
- le journal ne s'affiche pas dans la console : les messages destinés à l'utilisateur restent les mêmes.

## Architecture

Le code est dans `src/main/java/taskflow`, réparti en quatre paquets :

- `modele` : les tâches et leurs règles (titre, priorité, échéance, identifiants) ;
- `vue` : l'affichage et la saisie dans la console ;
- `controleur` : le menu et l'enchaînement des actions ;
- `persistance` : la lecture et l'écriture du fichier de données.

`Main` crée et relie les objets, fait préparer le fichier de données par `DemarrageControleur`, puis lance le menu. Les règles détaillées sont dans [`CONTRIBUTING.md`](CONTRIBUTING.md).

## Limites connues

- Aucun avertissement n'apparaît en quittant : les changements non sauvegardés sont perdus.
- On ne peut pas supprimer une tâche.
- Un titre ne peut pas être `0`, puisque `0` annule l'ajout.
- Le chemin du fichier est fixé au lancement et ne change pas pendant la session.
- Si l'écriture est interrompue (disque plein, arrêt brutal), le fichier peut rester incomplet.
- Au chargement, les lignes mal formées sont ignorées et le démarrage continue ; la sauvegarde suivante réécrit le fichier sans elles.
- Si la lecture échoue pour une autre raison, par exemple un fichier qui n'est pas en UTF-8, un message s'affiche, mais le programme démarre avec une liste vide ; une sauvegarde remplace alors le fichier.
