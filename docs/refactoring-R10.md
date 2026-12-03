# R10 — Simplification de la gestion des échéances

## Diagnostic

| ID | Mauvaise odeur | Emplacement dans v1.0.0 (1e12c17) | Pourquoi c'est gênant | Refactoring choisi |
|---|---|---|---|---|
| R10 | Méthode trop longue (Long Method) | src/taskflow/controleur/GererEcheanceAction.java — classe GererEcheanceAction, méthode gerer(), lignes 19 à 72 (case "1" : lignes 47 à 56) | La méthode vérifie l'identifiant, recherche la tâche et traite elle-même chaque action sur l'échéance : le switch est difficile à lire, et toute évolution de la définition d'une échéance oblige à modifier cette longue méthode. | Extract Method |

- Issue : [#92](https://github.com/inf1763-equipe-07/TaskFlow/issues/92)
- Branche : refactor/R10-simplifier-echeance
- Pull Request : [#113](https://github.com/inf1763-equipe-07/TaskFlow/pull/113)

## Avant

Le `case "1"` de `gerer()` contient directement la saisie de la date,
sa validation et les deux affichages :

```java
case "1":
    String texteDate = vue.demanderDate();

    try {
        tache.definirEcheance(texteDate);
        vue.afficherSucces(tache);
    } catch (SaisieInvalideException e) {
        vue.afficherErreur(e.getMessage());
    }
    break;
```

## Après

Ce traitement est extrait dans une méthode privée `definirEcheance(Tache tache)`,
que le `case "1"` appelle :

```java
case "1":
    definirEcheance(tache);
    break;
```

```java
private void definirEcheance(Tache tache) {
    String texteDate = vue.demanderDate();

    try {
        tache.definirEcheance(texteDate);
        vue.afficherSucces(tache);
    } catch (SaisieInvalideException e) {
        vue.afficherErreur(e.getMessage());
    }
}
```

Le code extrait est identique, à l'indentation près. Les autres actions du `switch`,
la vérification de l'identifiant et les messages ne changent pas.

## Ce que ça facilite

- Le `switch` montre d'un coup d'œil les trois choix : définir, retirer ou annuler.
- `gerer()` passe de 54 à 47 lignes et ne contient plus de `try/catch` dans le `switch`.
- La journalisation d'une date refusée (volet C, niveau WARN) pourra être ajoutée dans `definirEcheance()` sans toucher au reste de `gerer()`.

## Refactoring par petits pas

| Commit | Transformation | Vérification |
|---|---|---|
| 35d7b55 | Extraction du `case "1"` dans `definirEcheance(Tache tache)` | 13/13 identiques |

## Vérification de non-régression

Compilation avec Java 21, puis 13 scénarios rejoués selon les conventions du filet de sécurité (#109) :
dossier de travail vide et fichier de données de départ connu.
Les références ont été produites avec `v1.0.0`, compilée à partir de `git archive v1.0.0`.

Résultat : `diff -r` n'affiche aucune ligne. `stdout`, `stderr`, code de sortie et fichier de données final
sont identiques aux références.

| Scénario | Comportement vérifié |
|---|---|
| demarrage-01 à demarrage-05, persistance-01 (#109) | Démarrage, chargement et sauvegarde |
| echeance-01-definir | Définir une échéance sur une tâche qui n'en a pas |
| echeance-02-modifier | Modifier une échéance existante |
| echeance-03-retirer | Retirer une échéance |
| echeance-04-annuler | Annuler (choix 0) : aucune modification |
| echeance-05-date-invalide | Date inexistante (2026-02-30), mauvais format (20-11-2026) et saisie vide : message d'erreur, échéance inchangée |
| echeance-06-identifiant-invalide | Identifiant inexistant (99), non numérique (abc), nul (0) et négatif (-3) |
| echeance-07-action-invalide | Action inconnue (9) |

Les scénarios d'échéance partent du fichier d'exemple de `v1.0.0`. Les scénarios 01 à 05
se terminent par une sauvegarde, pour comparer aussi le fichier écrit.

Aucune sortie de référence modifiée. Aucun changement de comportement.

Les scénarios d'échéance et leurs références sont disponibles dans le commit
[012fc46](https://github.com/inf1763-equipe-07/TaskFlow/commit/012fc46), en attendant leur intégration
au filet de sécurité collectif (#108).

Limite : sous Windows, `chmod 000` n'a pas d'effet :
`demarrage-05-fichier-illisible` ne teste pas le cas du fichier illisible.

Ce fichier sera intégré à `docs/refactoring.md` après la fusion des PR ouvertes qui modifient ce fichier.
