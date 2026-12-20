# TaskFlow

Application Java en console pour gérer une liste de tâches. Projet de l'équipe 07, cours INF1763 (UQO), automne 2026. La version 1.1.0, livrée au mini-projet 2, ajoute à la version 1.0.0 du mini-projet 1 l'export Excel, le journal et la construction avec Maven. La version 1.2.0 introduit les tests automatisés, la configuration externalisée, Docker, le résumé des tâches et la CI/CD.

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
- exporter les tâches dans un fichier Excel (.xlsx) ;
- signaler un échec de sauvegarde, sans jamais annoncer une fausse réussite ;
- recharger les tâches au démarrage ;
- tenir un journal de ce que fait l'application.

## Prérequis

JDK 21. Le JDK fournit `javac`, qui compile le code, et `java`, qui lance le programme. On vérifie leur version dans un terminal avec `java -version` et `javac -version` : les deux doivent indiquer 21.

Maven n'a pas besoin d'être installé : le dépôt contient le Maven Wrapper (`mvnw`, `mvnw.cmd` et le dossier `.mvn/`). Au premier lancement, il télécharge Maven 3.9.16 et les bibliothèques du projet depuis Maven Central, ce qui demande une connexion Internet.

## Compiler et lancer

Les commandes se lancent depuis la racine du dépôt, avec le JDK 21 installé (voir Prérequis).

Linux, macOS ou Git Bash :

```
./mvnw clean package
APP_ENV=dev RAPPORTS_CLE="test-$RANDOM" java -jar target/taskflow-1.2.0-all.jar
```

PowerShell :

```
.\mvnw.cmd clean package
$env:APP_ENV = "dev"
$env:RAPPORTS_CLE = [guid]::NewGuid().ToString()
java -jar target\taskflow-1.2.0-all.jar
```

`./mvnw clean package` produit deux JAR dans `target/` : `taskflow-<version>.jar` (nos classes seulement) et **`taskflow-<version>-all.jar`**, le JAR exécutable, qui contient aussi toutes les bibliothèques. C'est lui qu'on lance, et lui seul suffit sur un poste qui n'a que Java 21. Pour la version 1.2.0, le fichier s'appelle `taskflow-1.2.0-all.jar`.

Deux options peuvent s'ajouter au lancement, seules ou ensemble :

- `--demo` démarre avec deux tâches de test, les mêmes que dans `donnees-test/exemple.txt`, sans lire le fichier de données ;
- un chemin en argument, par exemple `essai.txt`, permet de choisir le fichier de données en l’absence de surcharge par `-Dtaskflow.donnees` ou `TASKFLOW_DONNEES`.

Remarques :

- Le menu s'affiche : on choisit une entrée par son numéro, et `0` quitte. Pendant un ajout, `0` annule la saisie.
- Le programme lit et écrit en UTF-8. Le terminal doit être en UTF-8 pour que les accents s'affichent bien ; sous Windows, on l'y met avec `chcp 65001` avant de lancer.
- Le dossier `target/` contient les fichiers générés par Maven. Git l'ignore, on peut le supprimer à tout moment.
## Configuration des environnements — MP3 (version 1.2.0)

TaskFlow utilise désormais une configuration externalisée. Le même JAR peut être exécuté dans les environnements dev, test et prod, sans recompilation.

### Paramètres configurables

| Propriété | Variable d'environnement | Valeur par défaut |
|---|---|---|
| Environnement actif | APP_ENV | dev |
| taskflow.donnees | TASKFLOW_DONNEES | Sauvegarde.txt |
| taskflow.exports | TASKFLOW_EXPORTS | export |
| rapports.url | RAPPORTS_URL | Selon l'environnement |
| rapports.cle | RAPPORTS_CLE | Aucune (obligatoire) |

### Ordre de priorité

Du plus prioritaire au moins prioritaire :

1. Paramètres JVM (-D).
2. Variables d'environnement.
3. Fichier application-<env>.properties.
4. Fichier application.properties.

Une valeur vide (paramètre JVM ou variable d'environnement) est traitée comme absente : c'est la valeur du niveau suivant qui s'applique. Une RAPPORTS_CLE vide reste donc refusée.

Le chemin de données fourni en argument reste accepté en l'absence de surcharge par -Dtaskflow.donnees ou TASKFLOW_DONNEES.

### Gestion des secrets

Le fichier .env.example indique les variables attendues. Copier ce modèle dans un fichier .env local et renseigner la clé secrète.

Le fichier .env est ignoré par Git. Il ne doit jamais être versionné.

Java ne charge pas automatiquement le fichier .env. Les variables doivent être exportées dans le terminal ou transmises au conteneur Docker.

Une clé absente ou vide, ou un environnement inconnu, provoque un arrêt immédiat avec un message explicite.

### Construction et lancement

Depuis la racine du projet, dans Git Bash :

```bash
./mvnw clean verify
```

Sous Windows, si les accents sont incorrects :

```bash
chcp.com 65001
```

Exemple de lancement en développement avec une clé fictive temporaire :

```bash
APP_ENV=dev RAPPORTS_CLE="test-$RANDOM" java -jar target/taskflow-1.2.0-all.jar --demo
```

Exemple de lancement en environnement test, avec le même JAR :

```bash
APP_ENV=test RAPPORTS_CLE="test-$RANDOM" java -jar target/taskflow-1.2.0-all.jar --demo
```

### Lancement dans Docker

La clé secrète doit aussi être fournie au conteneur, sinon TaskFlow s'arrête au démarrage :

```bash
docker run -it --rm -e RAPPORTS_CLE="test-$RANDOM" taskflow:1.2.0
```

Avec un fichier `.env` local, on peut transmettre toutes les variables d'un coup :

```bash
docker run -it --rm --env-file .env taskflow:1.2.0
```

### Conserver les tâches et récupérer les exports dans Docker

Construire le JAR puis l'image, depuis la racine du dépôt :

```bash
./mvnw clean package
docker build -t taskflow:1.2.0 .
```

Lancer TaskFlow avec le fichier `.env`, l'environnement `test`, un volume nommé pour les données et le dossier `export/` du dépôt pour les classeurs Excel :

```bash
export MSYS_NO_PATHCONV=1
docker run -it --rm --env-file .env \
  -e APP_ENV=test \
  -e TASKFLOW_DONNEES=/donnees/Sauvegarde.txt \
  -e TASKFLOW_EXPORTS=/exports \
  -v taskflow-donnees:/donnees \
  -v "$(pwd -W)/export:/exports" \
  taskflow:1.2.0
```

- Les options `-e` remplacent les valeurs du `.env` : les chemins de `.env.example` sont relatifs et resteraient dans le conteneur, supprimé à la sortie.
- Le fichier de données est écrit dans le volume `taskflow-donnees` : les tâches sauvegardées sont retrouvées au lancement suivant, même après la suppression du conteneur.
- Les classeurs exportés apparaissent dans le dossier `export/` du dépôt, ignoré par Git.
- Sous Git Bash, `MSYS_NO_PATHCONV=1` empêche la conversion de `/donnees` en chemin Windows, et `$(pwd -W)` donne le chemin Windows du dépôt pour le montage.
- `export` garde `MSYS_NO_PATHCONV=1` pour tout le terminal : lancer `unset MSYS_NO_PATHCONV` avant `./mvnw`, sinon Maven échoue avec « Could not find or load main class org.codehaus.plexus.classworlds.launcher.Launcher ».
- Sous macOS ou Linux (WSL), ne pas exporter `MSYS_NO_PATHCONV` et monter le dossier avec `-v "$(pwd)/export:/exports"`.
- Dans `.env`, écrire les valeurs sans guillemets ni commentaire en fin de ligne : `--env-file` les transmet tels quels.

Supprimer le volume et les tâches qu'il contient :

```bash
docker volume rm taskflow-donnees
```

### Tests automatisés

La commande `./mvnw clean verify` exécute les tests JUnit et génère le rapport JaCoCo :

`target/site/jacoco/index.html`

La classe ConfigurationTest vérifie notamment les environnements, la priorité des paramètres et le refus des configurations invalides.

### Lancer TaskFlow avec Docker Compose

Le fichier `compose.yaml` décrit le service `taskflow` : construction de l'image `taskflow:1.2.0`, fichier `.env`, environnement `test`, volume nommé pour les données et montage du dossier `export/` pour les classeurs Excel. Depuis la racine du dépôt, dans Git Bash :

```bash
./mvnw clean package
docker compose run --rm taskflow
```

- L'image est reconstruite à chaque lancement à partir du dernier JAR ; Compose ne lance pas Maven, d'où `./mvnw clean package` après une modification du code.
- Les valeurs de `environment` remplacent celles du `.env`. Pour un autre environnement : `docker compose run --rm -e APP_ENV=prod taskflow`.
- Les tâches sauvegardées restent dans le volume `taskflow_donnees` d'un lancement à l'autre ; les classeurs exportés apparaissent dans `export/`.
- `MSYS_NO_PATHCONV` et `$(pwd -W)` ne sont pas nécessaires : le montage est écrit dans `compose.yaml`. Si `MSYS_NO_PATHCONV=1` a été exporté pour `docker run`, lancer `unset MSYS_NO_PATHCONV` avant `./mvnw`, sinon Maven échoue avec « Could not find or load main class org.codehaus.plexus.classworlds.launcher.Launcher ».
- `docker compose config --quiet` vérifie le fichier ; sans `--quiet`, la commande affiche aussi la clé secrète du `.env`.

Faire le ménage des données de développement, volume et tâches compris (le dossier `export/` reste) :

```bash
docker compose down -v
```

Cette commande efface uniquement les données d'essai du dépôt : ne jamais la lancer sur les données à conserver en production (voir « Installer une version publiée avec Docker »).

## Archive du MP2 — Installer la version 1.1.0

La [Release v1.1.0](https://github.com/inf1763-equipe-07/TaskFlow/releases/tag/v1.1.0) fournit le JAR exécutable `taskflow-1.1.0-all.jar` ; le lien est actif dès la publication de la Release. Ce JAR contient ses bibliothèques : il suffit de Java 21, sans Maven. On le lance depuis le dossier où l'on veut garder ses données (voir Fichier de données) :

```
java -jar taskflow-1.1.0-all.jar
```

## Installer une version publiée avec Docker

À chaque fusion dans `main`, le pipeline publie l'image `ghcr.io/inf1763-equipe-07/taskflow`, étiquetée par le numéro du run (`:11`, `:17`…). Le paquet est public : la liste des versions est sur la [page du paquet](https://github.com/orgs/inf1763-equipe-07/packages/container/package/taskflow).

Un poste qui n'a que Docker suffit : ni le code, ni Git, ni Maven, ni Java. On y crée un dossier qui joue le rôle de la machine d'exploitation ; ce dossier n'est pas un dépôt Git.

### 1. Créer le dossier

```bash
mkdir serveur-taskflow
cd serveur-taskflow
```

### 2. La configuration : `serveur-taskflow/.env`

```
APP_ENV=prod
RAPPORTS_CLE=<clé de production>
TASKFLOW_DONNEES=/donnees/Sauvegarde.txt
TASKFLOW_EXPORTS=/exports
```

Ce fichier contient la clé : il reste sur le poste et n'est jamais versionné. Les valeurs s'écrivent sans guillemets. Les deux chemins désignent des dossiers du conteneur, montés à l'étape suivante.

### 3. La version à lancer : `serveur-taskflow/compose.yaml`

```yaml
services:
  taskflow:
    image: ghcr.io/inf1763-equipe-07/taskflow:17
    env_file: .env
    volumes:
      - taskflow-donnees:/donnees
      - ./exports:/exports

volumes:
  taskflow-donnees:
```

| Ligne | Rôle |
|---|---|
| `image: …/taskflow:17` | La version à installer, téléchargée du registre. Aucun `build:` : rien n'est compilé sur ce poste. |
| `env_file: .env` | La configuration et la clé, lues dans le `.env` du dossier. |
| `taskflow-donnees:/donnees` | Le volume nommé qui contient le fichier de données : les tâches survivent à la suppression du conteneur et au changement de version. |
| `./exports:/exports` | Les classeurs Excel exportés apparaissent dans `serveur-taskflow/exports`. |

### 4. Récupérer et lancer la version

```bash
docker compose pull
docker compose run --rm taskflow
```

`docker compose pull` télécharge l'image indiquée. `docker compose run` lance TaskFlow en mode interactif (le menu se pilote au clavier), et `--rm` supprime le conteneur à la sortie ; le volume, lui, reste. `docker image ls ghcr.io/inf1763-equipe-07/taskflow` montre les versions présentes sur le poste.

### Revenir à la version précédente

Si la dernière version pose problème, on relance la précédente, qui existe toujours, identique, dans le registre : rien à recompiler.

1. Dans `compose.yaml`, remplacer le numéro par celui de la version précédente (ici `:17` par `:11`), puis enregistrer.
2. Récupérer et relancer :

   ```bash
   docker compose pull
   docker compose run --rm taskflow
   ```

Les tâches enregistrées sont toujours là : elles sont dans le volume `taskflow-donnees`, pas dans l'image. Ne jamais lancer `docker compose down -v` ni `docker volume rm` : ces commandes suppriment le volume et les tâches qu'il contient.

Une fois le problème corrigé par une pull request, le pipeline publie une nouvelle version : on remet son numéro dans `compose.yaml` de la même façon.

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
7. Exporter en .xlsx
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

Par défaut, le fichier s'appelle `Sauvegarde.txt` et se trouve dans le **dossier depuis lequel on lance le programme**, et non dans le dossier du JAR :

- lancé depuis la racine du dépôt avec les commandes ci-dessus, TaskFlow utilise `Sauvegarde.txt` à la racine ;
- lancé depuis un autre dossier, il utilise le `Sauvegarde.txt` de ce dossier, ou en crée un vide : les tâches enregistrées ailleurs n'y apparaissent pas ;
- lancé depuis `target/`, il utilise `target/Sauvegarde.txt`, que `./mvnw clean` supprime avec tout le dossier : on évite donc de lancer TaskFlow depuis `target/` ;
- le chemin du fichier de données peut être personnalisé par `-Dtaskflow.donnees`, `TASKFLOW_DONNEES` ou un argument de lancement, selon les règles de priorité de la configuration.

Le fichier est en UTF-8, avec une ligne par tâche : `id;priorite;echeance;statut;titre`.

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

Les fichiers créés par la version 1.0.0 sont relus et réécrits sans perte par la version 1.1.0, sous Windows comme sous Linux. Un tel fichier, avec des données fictives, est fourni dans [`verification/donnees/compatibilite-01-aller-retour.txt`](verification/donnees/compatibilite-01-aller-retour.txt) : les scénarios `compatibilite-01-aller-retour` et `compatibilite-02-fichier-vide` le vérifient, avec leurs résultats dans [`docs/verification.md`](docs/verification.md) et la [revue de la PR #122](https://github.com/inf1763-equipe-07/TaskFlow/pull/122).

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
- si plusieurs lignes portent le même identifiant, seule la première est chargée et les suivantes sont ignorées avec le message « Ligne N ignorée (identifiant X en double) » ;
- si certaines lignes sont mal formées (champ manquant, valeur inconnue, date ou identifiant invalide), elles sont ignorées avec le message « Ligne N ignorée », et le démarrage continue avec les tâches valides.

En mode `--demo`, le fichier n'est pas lu : une sauvegarde remplace alors son contenu par les tâches en mémoire.

## Export Excel

L'entrée 7 « Exporter en .xlsx » écrit toutes les tâches en mémoire dans un classeur Excel :

- S'il n'y a aucune tâche, le programme affiche « Aucune tâche à exporter. », sans rien demander, et aucun fichier n'est créé.
- Sinon, il demande une confirmation (1 = Oui, 0 = Annuler) ; une autre réponse affiche « Réponse invalide : tapez 1 ou 0. », puis la question est reposée. `0` revient au menu sans rien créer.
- Il demande ensuite un nom de fichier. Si on appuie sur Entrée sans nom, le fichier s'appelle `taches_AAAA-MM-JJ_HH-mm-ss.xlsx`, avec la date et l'heure de l'export. L'extension `.xlsx` est ajoutée si elle manque, et les caractères interdits dans un nom de fichier (`\ / : * ? " < > |`) sont retirés.
- Le fichier est créé dans le dossier `export/` du dossier de lancement, créé au besoin, quel que soit le chemin du fichier de données.
- La feuille « Tâches » contient une ligne d'en-tête, puis une ligne par tâche, avec cinq colonnes : ID, Titre, Priorité, Échéance, Statut. La priorité et le statut sont écrits comme à l'écran (`Élevée`, `À faire`…).
- Une tâche sans échéance produit une cellule vide dans la colonne Échéance.
- Si l'export réussit, le programme affiche « Tâches exportées dans » suivi du chemin du fichier.
- Si l'écriture échoue (dossier inaccessible, fichier ouvert dans Excel…), le programme affiche « Erreur : impossible d'exporter les tâches dans le dossier export. Vérifiez que ce dossier est accessible et que le fichier n'est pas ouvert dans Excel. », jamais un message de réussite. L'échec est journalisé (ERROR) et le menu continue.

## Résumé des tâches

L'entrée 8 « Produire et envoyer le résumé des tâches » permet d'afficher un résumé de l'ensemble des tâches et de simuler son envoi au service de rapports.

Le résumé présente notamment :

- le nombre total de tâches ;
- le nombre de tâches à faire ;
- le nombre de tâches terminées ;
- le nombre de tâches en retard.

La clé de configuration utilisée pour le service de rapports est masquée à l'affichage : seuls ses quatre premiers caractères sont visibles, suivis de `****`.

L'envoi du résumé est simulé : aucune transmission réelle à un service externe n'est effectuée.

Si la production ou l'envoi simulé du résumé échoue, TaskFlow affiche un message d'erreur explicite et journalise l'échec. Le programme ne présente pas l'opération comme réussie.

## Journal

TaskFlow tient un journal pour comprendre un problème après coup :

- il est écrit dans `logs/taskflow.log`, dans le dossier de lancement, créé au besoin ; Git ignore le dossier `logs/` ;
- chaque jour, le journal de la veille est renommé `logs/taskflow-AAAA-MM-JJ.log` ; les archives des 30 derniers jours sont conservées, les plus anciennes sont supprimées ;
- chaque ligne, en UTF-8, donne la date et l'heure, le fil d'exécution, le niveau, la classe et le message, par exemple `2026-12-04 10:15:02.418 [main] INFO  taskflow.Main - Démarrage de l'application TaskFlow.` ;
- `INFO` signale le démarrage et l'arrêt, le nombre de tâches chargées, les sauvegardes et les exports réussis, et chaque tâche ajoutée ou modifiée ; `WARN`, une saisie refusée, un identifiant inconnu ou une tâche déjà terminée ; `ERROR`, un fichier illisible, une ligne mal formée et l'échec d'une sauvegarde ou d'un export ;
- le journal contient les identifiants des tâches, jamais leur titre ;
- le journal ne s'affiche pas dans la console : les messages destinés à l'utilisateur restent les mêmes.

## Architecture

Le code est dans `src/main/java/taskflow`, réparti en quatre paquets :

- `modele` : les tâches et leurs règles (titre, priorité, échéance, identifiants) ;
- `vue` : l'affichage et la saisie dans la console ;
- `controleur` : le menu et l'enchaînement des actions ;
- `persistance` : la lecture et l'écriture du fichier de données, et l'export Excel.

`Main` crée et relie les objets, fait préparer le fichier de données par `DemarrageControleur`, puis lance le menu. La configuration du journal est dans `src/main/resources/logback.xml`. Les règles détaillées sont dans [`CONTRIBUTING.md`](CONTRIBUTING.md).

## Limites et anomalies connues

- Aucun avertissement n'apparaît en quittant : les changements non sauvegardés sont perdus.
- On ne peut pas supprimer une tâche.
- Un titre ne peut pas être `0`, puisque `0` annule l'ajout.
- Le chemin du fichier est fixé au lancement et ne change pas pendant la session.
- Si l'écriture est interrompue (disque plein, arrêt brutal), le fichier peut rester incomplet.
- Un export remplace sans avertissement un fichier du même nom dans `export/`.
- Au chargement, les lignes mal formées sont ignorées et le démarrage continue ; la sauvegarde suivante réécrit le fichier sans elles.
- Si la lecture échoue pour une autre raison, par exemple un fichier qui n'est pas en UTF-8, un message s'affiche, mais le programme démarre avec une liste vide ; une sauvegarde remplace alors le fichier.

## Documentation

[Documentation générale de TaskFlow 1.2.0](docs/Documentation_TaskFlow.docx)
