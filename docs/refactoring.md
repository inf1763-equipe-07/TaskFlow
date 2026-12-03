# Refactoring de TaskFlow — Mini-projet 2

Version de référence : v1.0.0 (1e12c17)

## 1. Tableau de diagnostic

| ID | Mauvaise odeur | Emplacement dans v1.0.0 | Problématique | Refactoring choisi |
|---|---|---|---|---|
| R1 | Méthode trop longue (Long Method) | src/taskflow/controleur/AjoutControleur.java — méthode ajouter(), lignes 19 à 79 | La saisie, la validation et la création sont regroupées dans une seule méthode, ce qui complique sa lecture et sa maintenance. | Extract Method |
| R2 | Commentaires (déodorant) | src/taskflow| Beaucoup de commentaires expliquent le fonctionnement de l'application ou des notes sur la séparation des travaux du premier projet , prenant de la place inutile dans le code.| Remove comments |
| R3 |  |  |  |  |
| R4 |  |  |  |  |
| R5 | Noms mystérieux (Mysterious Name) | src/taskflow/modele/TacheService.java — newDir (l. 201-203), newFichier (l. 205-217), isCorrupt (l. 219-224), chargement (l. 190-198) ; appels dans Main.java, l. 68, 81, 83, 89 | Les noms mélangent anglais et français ; isCorrupt teste seulement le droit de lecture, pas le contenu ; charger et chargement se confondent. | Rename |
| R6 | Nombre et chaîne magiques, modification en rafale (Shotgun Surgery) | src/taskflow/modele/TacheService.java — `split(";", 5)` (l. 168) et `champs.length < 5` (l. 169) ; src/taskflow/persistance/FichierTacheRepository.java — `String.join(";", …)` (l. 50) | Le format du fichier est défini par des valeurs écrites en dur à plusieurs endroits : changer le séparateur à l'écriture sans la lecture empêcherait de recharger les fichiers. Le 5 ne dit pas qu'il s'agit du nombre de champs, titre compris. | Replace Magic Literal (constantes) |
| R8 | Responsabilités mêlées, couplage fort (affichage et lecture du fichier dans le modèle) | src/taskflow/modele/TacheService.java — charger (l. 160-188), chargement (l. 190-198), newDir, newFichier, isCorrupt (l. 201-224), System.out/err l. 170, 184, 194, 196, 210, 214 ; squelette FichierTacheRepository.charger (l. 62-64) | Le modèle dépend de java.io, java.nio et de la console : impossible de changer le format du fichier ou un message sans toucher aux règles des tâches. La lecture et l'écriture du fichier sont dans deux classes différentes. | Move Function |
| R9 | Méthode trop longue et affichage mêlé à la logique (couplage fort) | src/taskflow/Main.java — main(), bloc de démarrage l. 62-95, System.err l. 72 et 84, System.exit l. 85 ; src/taskflow/modele/TacheService.java — System.err « Ligne N ignorée » l. 170 et 184 | Main doit seulement créer et relier les objets ; il contient ici toute la logique du démarrage et écrit directement sur la console. La lecture du fichier affiche elle-même ses avertissements. | Extract Class (DemarrageControleur, DemarrageVue) |

## 2. Refactorings réalisés

### R1 — Simplification de la méthode ajouter()

- Issue : #90
- Branche : refactor/R1-simplifier-ajout
- Pull Request : [#96](https://github.com/inf1763-equipe-07/TaskFlow/pull/96)

#### Avant

La méthode ajouter() contient directement les boucles
de saisie et de validation.

```java
String titre = vue.demanderTitre();

while (true) {
    if ("0".equals(titre.trim())) {
        return;
    }

    try {
        service.validerTitre(titre);
        break;
    } catch (SaisieInvalideException e) {
        vue.afficherErreur(e.getMessage());
        titre = vue.demanderTitre();
    }
}
```

#### Après

La méthode ajouter() délègue les traitements
à trois méthodes privées spécialisées.

```java
public void ajouter() {
    String titre = demanderTitreValide();

    if (titre == null) {
        return;
    }

    String prioriteSaisie = demanderPrioriteValidee();

    if (prioriteSaisie == null) {
        return;
    }

    saisirEcheanceEtCreer(titre, prioriteSaisie);
}
```

#### Bénéfices

- Méthode principale plus courte et plus lisible.
- Séparation des différentes étapes de validation.
- Maintenance et évolution du code facilitées.
- Conservation des règles de validation et d'annulation.

#### Refactoring par petits pas

| Commit | Transformation | Vérification console |
|---|---|---|
| ac38158 | Extraction de la validation du titre | 8/8 OK |
| 88610c0 | Extraction de la validation de la priorité | 8/8 OK |
| 61215cb | Extraction de la gestion de l'échéance et de la création | 8/8 OK |

#### Vérification de non-régression

Les huit scénarios suivants ont été rejoués après
chaque transformation :

- 01-affichage.txt
- 02-ajout-valide.txt
- 03-erreurs.txt
- 04-modification.txt
- 05-echeance.txt
- 06-sauvegarde.txt
- 07-rechargement.txt
- 08-annulation.txt

Compilation réussie avec Java 21.
Aucune différence détectée par diff dans les sorties console.
Aucune sortie de référence modifiée.

Aucun changement de comportement observé.

Les références sont provisoirement conservées localement,
en attendant leur intégration au filet de sécurité collectif.

### R2 — Commentaires inutiles

- Issue : #91
- Branche : refactor/R2-commentaires
- Pull Request : [#96](https://github.com/inf1763-equipe-07/TaskFlow/pull/96)

#### Bénéfices

- Clarté du code
- Moins de lignes = fichiers plus petits et optimisés


#### Vérification de non-régression

Les huit scénarios suivants ont été rejoués après
chaque transformation :

- 01-affichage.txt
- 02-ajout-valide.txt
- 03-erreurs.txt
- 04-modification.txt
- 05-echeance.txt
- 06-sauvegarde.txt
- 07-rechargement.txt
- 08-annulation.txt

Compilation réussie avec Java 21.
Aucune différence détectée par diff dans les sorties console.
Aucune sortie de référence modifiée.

Aucun changement de comportement observé.
### R5 — Renommage des méthodes du chargement

- Issue : #110
- Branche : refactor/R5-renommer-chargement
- Pull Request : [#111](https://github.com/inf1763-equipe-07/TaskFlow/pull/111)

#### Avant

```java
public void chargement(Path sauvegarde) { … }
public static Path newDir(Path dossier) throws IOException { … }
public void newFichier(File sauvegarde) { … }
public boolean isCorrupt(File fichier) {
    if (fichier.canRead()) {
        return false;
    }
    else { return true; }
}
```

#### Après

```java
public void chargerDepuis(Path sauvegarde) { … }
public static Path creerDossier(Path dossier) throws IOException { … }
public void creerFichierVide(File sauvegarde) { … }
public boolean estIllisible(File fichier) { … }   // corps inchangé
```

Seuls les noms changent (F2 dans VS Code, qui met aussi à jour les appels dans `Main`). Le corps des méthodes et les messages affichés sont identiques.

#### Ce que ça facilite

- `estIllisible` dit ce que la méthode vérifie vraiment (le droit de lecture) : on ne la confondra plus avec la détection d'un fichier mal formé, ce qui compte pour la journalisation des erreurs (volet C).
- `chargerDepuis` (remplace les tâches) se distingue de `charger` (lit le fichier).
- Le déplacement de ces méthodes vers la persistance (R8, #94) sera plus facile à suivre et à relire.

#### Refactoring par petits pas

| Commit | Transformation | Vérification |
|---|---|---|
| ed8e1ef | `newDir` → `creerDossier` | 6/6 identiques |
| 6c448ca | `newFichier` → `creerFichierVide` | 6/6 identiques |
| 21c34bc | `isCorrupt` → `estIllisible` | 6/6 identiques |
| 66e0df3 | `chargement` → `chargerDepuis` | 6/6 identiques |

#### Vérification de non-régression

Après chaque pas : compilation avec Java 21, puis les 6 scénarios de `verification/` (#109) rejoués. `stdout`, `stderr`, code de sortie et fichier de données final identiques aux références de `v1.0.0` :

- demarrage-01-fichier-absent
- demarrage-02-fichier-exemple
- demarrage-03-ligne-mal-formee
- demarrage-04-dossier-absent
- demarrage-05-fichier-illisible
- persistance-01-sauvegarde

Aucune sortie de référence modifiée. Aucun changement de comportement.

### R8 — Déplacement de la lecture du fichier vers la persistance

- Issue : #94
- Branche : refactor/R8-deplacer-lecture-fichier
- Pull Request : [#117](https://github.com/inf1763-equipe-07/TaskFlow/pull/117)

#### Avant

`TacheService` (paquet `modele`) lisait et analysait le fichier, créait le fichier et son dossier, et écrivait sur la console. `FichierTacheRepository.charger()` était un squelette inutilisé :

```java
// TacheService
public static List<Tache> charger(Path sauvegarde) throws IOException {
    List<String> lignes = Files.readAllLines(sauvegarde, StandardCharsets.UTF_8);
    …
}

public void chargerDepuis(Path sauvegarde) {
    try {
        remplacer(charger(sauvegarde));
    } catch (NoSuchFileException e) {
        System.out.println("Le fichier n'existe pas");
    } …
}

public void creerFichierVide(File sauvegarde) {
    try {
        sauvegarde.createNewFile();
        System.out.println("Aucun fichier de sauvegarde trouve, un nouveau a ete cree");
    } …
}

// FichierTacheRepository
public List<Tache> charger(Path chemin) throws IOException {
    return List.of();
}
```

#### Après

La lecture et l'écriture du fichier sont dans `FichierTacheRepository`. `TacheService` ne garde que les règles sur les tâches et passe par le repository. Les messages console remontent dans `Main` (R9 les déplacera dans une vue) :

```java
// TacheService : plus aucun import java.io (sauf IOException) ni java.nio.file.Files
public void chargerDepuis(Path sauvegarde) throws IOException {
    remplacer(repository.charger(sauvegarde));
}

// FichierTacheRepository
@Override
public List<Tache> charger(Path sauvegarde) throws IOException { … }   // code déplacé tel quel
public static Path creerDossier(Path dossier) throws IOException { … }
public void creerFichierVide(File sauvegarde) throws IOException { … }
public boolean estIllisible(File fichier) { … }
```

#### Ce que ça facilite

- Le format du fichier n'est plus défini que dans `FichierTacheRepository` : lecture et écriture côte à côte. R6 peut maintenant le décrire par des constantes partagées.
- `TacheService` (modèle) n'affiche plus rien et ne touche plus au système de fichiers : on peut le tester ou le réutiliser sans fichier ni console.
- La journalisation (volet C) des erreurs de lecture se placera dans la persistance, et celle des messages utilisateur dans le contrôleur de démarrage (R9).

#### Refactoring par petits pas

| Commit | Transformation | `rejouer.sh` |
|---|---|---|
| cb21c8c | Déplacer `charger` et `parserLigne` dans `FichierTacheRepository.charger()`, à la place du squelette | 6 OK, 0 KO |
| 6bcd99b | Déplacer `creerDossier`, `creerFichierVide` et `estIllisible` dans `FichierTacheRepository` | 6 OK, 0 KO |
| 40910c7 | Remonter dans `Main` les messages console et les `try/catch` qui les affichent | 6 OK, 0 KO |
| da56d03 | Retirer les imports devenus inutiles dans `TacheService` et `TacheRepository` | 6 OK, 0 KO |

#### Vérification de non-régression

Après chaque pas : compilation avec Java 21, puis `verification/rejouer.sh` : **6 OK, 0 KO**. `stdout`, `stderr`, code de sortie et fichier de données final identiques aux références de `v1.0.0`. Les messages sont restés identiques au caractère près et sur le même flux.

Limite : les messages « Le fichier n'existe pas », « Erreur de lecture » et « Une erreur s'est produite » ne sont produits par aucun scénario (ils demandent une erreur d'entrée-sortie au moment précis de la lecture ou de la création). Leur conservation se vérifie à la lecture du diff : même texte, même flux, même condition.

Aucune sortie de référence modifiée. Aucun changement de comportement.

### R6 — Constantes du format de fichier

- Issue : #95
- Branche : refactor/R6-constantes-format-fichier
- Pull Request : [#118](https://github.com/inf1763-equipe-07/TaskFlow/pull/118)

#### Avant

Après R8, la lecture et l'écriture sont dans `FichierTacheRepository`, mais le format reste décrit par des valeurs écrites en dur :

```java
return String.join(";", String.valueOf(tache.id()), tache.priorite().name(), echeance,
        tache.statut().name(), tache.titre());
…
String[] champs = ligne.split(";", 5);
if (champs.length < 5) {
```

#### Après

```java
// Sépare les champs d'une ligne du fichier : id;priorite;echeance;statut;titre
private static final String SEPARATEUR = ";";

// Nombre de champs d'une ligne. Le titre est le dernier : il peut contenir des « ; »
private static final int NB_CHAMPS = 5;
…
return String.join(SEPARATEUR, String.valueOf(tache.id()), tache.priorite().name(), echeance,
        tache.statut().name(), tache.titre());
…
String[] champs = ligne.split(SEPARATEUR, NB_CHAMPS);
if (champs.length < NB_CHAMPS) {
```

#### Ce que ça facilite

- La lecture et l'écriture partagent le même séparateur : on ne peut plus modifier l'un sans l'autre.
- `NB_CHAMPS` explique pourquoi `split` est limité : le titre, en dernier, garde ses « ; ».
- Ajouter un champ au format (par exemple une date de création) se fera en un seul endroit.

#### Refactoring par petits pas

| Commit | Transformation | `rejouer.sh` |
|---|---|---|
| 072c72b | `";"` → constante `SEPARATEUR` (lecture et écriture) | 6 OK, 0 KO |
| 1edd0ac | `5` → constante `NB_CHAMPS` (`split` et test de longueur) | 6 OK, 0 KO |

#### Vérification de non-régression

Après chaque pas : compilation avec Java 21, puis `verification/rejouer.sh` : **6 OK, 0 KO**. Les scénarios `demarrage-02` et `demarrage-03` vérifient la lecture (lignes incomplètes, titre contenant « ; »), et `persistance-01` le fichier écrit, comparé à la référence.

Aucune sortie de référence modifiée. Aucun changement de comportement.

### R9 — Extraction du démarrage hors de Main

- Issue : #119
- Branche : refactor/R9-extraire-demarrage
- Pull Request : [#121](https://github.com/inf1763-equipe-07/TaskFlow/pull/121)

#### Avant

Après R8, `Main.main()` contenait encore toute la logique du démarrage et ses messages, et la persistance affichait elle-même les lignes ignorées :

```java
// Main.main()
if (dossier != null && !dossier.exists()) {
    try {
        FichierTacheRepository.creerDossier(dossier.toPath());
    } catch (IOException e) {
        System.err.println("Une erreur est survenue lors de la creation du dossier");
        return;
    }
}
if (!sauvegarde.exists()) {
    …
} else if (repository.estIllisible(sauvegarde)) {
    System.err.println("Erreur: Le fichier de données est illisible. Démarrage interrompu");
    System.exit(1);
} else {
    …
}

// FichierTacheRepository.charger()
System.err.println("Ligne " + (i + 1) + " ignorée");
```

#### Après

Trois classes, trois responsabilités : `DemarrageControleur` décide, `DemarrageVue` affiche, `FichierTacheRepository` lit le fichier. `Main` ne fait plus que relier les objets et décider de l'arrêt du programme :

```java
// Main.main()
DemarrageControleur demarrage =
        new DemarrageControleur(repository, service, demarrageVue, chemin.toFile());

DemarrageControleur.Resultat resultat = demarrage.demarrer();
if (resultat == DemarrageControleur.Resultat.ARRETER) {
    return;
}
if (resultat == DemarrageControleur.Resultat.ARRETER_EN_ERREUR) {
    System.exit(1);
}

// DemarrageControleur.demarrer() : même logique qu'avant, messages confiés à la vue
} else if (repository.estIllisible(sauvegarde)) {
    vue.afficherFichierIllisible();
    return Resultat.ARRETER_EN_ERREUR;
}

// FichierTacheRepository.charger() : la ligne ignorée est mémorisée, la vue l'affiche
lignesIgnorees.add("Ligne " + (i + 1) + " ignorée");
```

`Console` gagne `afficherSurErreur()`, pour que les messages qui allaient sur `stderr` y restent.

#### Ce que ça facilite

- L'architecture MVC est respectée partout : plus aucun `System.out` ni `System.err` hors de `Console`, et `Main` ne contient plus de règle.
- La journalisation (volet C) du démarrage (nombre de tâches chargées, fichier illisible) se placera dans `DemarrageControleur`, sans toucher à `Main`.
- Les messages du démarrage sont regroupés dans une seule vue : les corriger (accents, formulation) se fera à un seul endroit, dans une PR `fix/…` distincte.

#### Refactoring par petits pas

| Commit | Transformation | `rejouer.sh` |
|---|---|---|
| 8c8b480 | Créer `DemarrageVue` et y faire passer les messages du démarrage (`Console.afficherSurErreur()` pour `stderr`) | 6 OK, 0 KO |
| 1c65f7e | Extraire le bloc de démarrage de `Main` dans `DemarrageControleur.demarrer()` ; `Main` garde `return` et `System.exit(1)` | 6 OK, 0 KO |
| 7bcb13f | La persistance mémorise les lignes ignorées, la vue les affiche sur `stderr` | 6 OK, 0 KO |

#### Vérification de non-régression

Après chaque pas : compilation avec Java 21, puis `verification/rejouer.sh` : **6 OK, 0 KO**. Les cinq scénarios `demarrage-…` passent par chaque branche de `demarrer()` : fichier absent, fichier valide, lignes mal formées (messages sur `stderr`), dossier absent, fichier illisible (code de sortie 1).

Limites :
- « Une erreur est survenue lors de la creation du dossier », « Une erreur s'est produite », « Le fichier n'existe pas » et « Erreur de lecture » ne sont déclenchés par aucun scénario. Leur conservation se vérifie dans le diff : même texte, même flux, même condition.
- Les messages `stdout` du démarrage passent maintenant par `Console`, qui écrit en UTF-8 comme le reste de l'application. Ils sont en ASCII, donc identiques ; seul « Erreur de lecture : … » pourrait afficher différemment un détail accentué sous Windows.

Aucune sortie de référence modifiée. Aucun changement de comportement.
