# R10 — Simplification de la gestion des échéances

Version de référence : v1.0.0 (1e12c17)

Ce fichier sera intégré à `docs/refactoring.md` (ligne du tableau de diagnostic et section 2)
après la fusion des PR ouvertes qui modifient ce fichier.

## Ligne du tableau de diagnostic

| ID | Mauvaise odeur | Emplacement dans v1.0.0 | Problématique | Refactoring choisi |
|---|---|---|---|---|
| R10 | Méthode trop longue (Long Method) | src/taskflow/controleur/GererEcheanceAction.java — méthode gerer(), lignes 19 à 72 (case "1" : lignes 47 à 56) | La méthode vérifie l'identifiant, recherche la tâche et traite elle-même chaque action possible sur l'échéance. | Extract Method |

## Section du refactoring

### R10 — Simplification de la gestion des échéances

- Issue : [#92](https://github.com/inf1763-equipe-07/TaskFlow/issues/92)
- Branche : refactor/R10-simplifier-echeance
- Pull Request : à compléter

#### Avant

Le `case "1"` de `gerer()` contient directement la saisie de la date,
sa validation et les deux affichages :

```java
switch (action) {
    case "1":
        String texteDate = vue.demanderDate();

        try {
            tache.definirEcheance(texteDate);
            vue.afficherSucces(tache);
        } catch (SaisieInvalideException e) {
            vue.afficherErreur(e.getMessage());
        }
        break;

    case "2":
        tache.retirerEcheance();
        vue.afficherRetraitSucces(tache);
        break;
    …
}
```

#### Après

Le traitement du `case "1"` est extrait dans une méthode privée
`definirEcheance(Tache tache)`. Le `switch` ne contient plus qu'un appel par action :

```java
switch (action) {
    case "1":
        definirEcheance(tache);
        break;

    case "2":
        tache.retirerEcheance();
        vue.afficherRetraitSucces(tache);
        break;
    …
}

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

Le code extrait est identique au caractère près ; seule son indentation change.
Le `break` reste dans le `switch`. Les autres actions, la vérification de l'identifiant,
la recherche de la tâche et les messages ne changent pas.

#### Ce que ça facilite

- Le `switch` se lit d'un coup d'œil : définir, retirer ou annuler.
- `gerer()` passe de 54 à 47 lignes et ne contient plus de `try/catch` imbriqué dans le `switch`.
- La définition d'une échéance est isolée dans une méthode au nom explicite : la journalisation d'une date refusée (volet C, niveau WARN) pourra y être ajoutée sans toucher au reste de `gerer()`.

#### Refactoring par petits pas

| Commit | Transformation | Vérification |
|---|---|---|
| 35d7b55 | Extraction du `case "1"` dans `definirEcheance(Tache tache)` | 13/13 identiques |

#### Vérification de non-régression

Compilation avec Java 21, puis 13 scénarios rejoués selon les conventions du filet de sécurité (#109) :
dossier de travail vide et fichier de données de départ connu.
`stdout`, `stderr`, code de sortie et fichier de données final sont identiques aux références de `v1.0.0` :
`diff -r` n'affiche aucune ligne, et les fichiers de données sont identiques octet par octet (`cmp`).

Les références ont été produites avec la version `v1.0.0`, compilée à partir de `git archive v1.0.0`,
et rejouées deux fois pour confirmer qu'elles sont stables.

| Scénario | Départ | Comportement vérifié |
|---|---|---|
| demarrage-01 à demarrage-05, persistance-01 | Filet de sécurité (#109) | Démarrage, chargement et sauvegarde |
| echeance-01-definir | Fichier d'exemple | Définir une échéance sur une tâche qui n'en a pas, puis sauvegarder |
| echeance-02-modifier | Fichier d'exemple | Modifier une échéance existante, puis sauvegarder |
| echeance-03-retirer | Fichier d'exemple | Retirer une échéance, puis sauvegarder |
| echeance-04-annuler | Fichier d'exemple | Annuler (choix 0) : aucune modification |
| echeance-05-date-invalide | Fichier d'exemple | Date inexistante (2026-02-30), mauvais format (20-11-2026) et saisie vide : message d'erreur, échéance inchangée |
| echeance-06-identifiant-invalide | Fichier d'exemple | Identifiant inexistant (99), non numérique (abc), nul (0) et négatif (-3) |
| echeance-07-action-invalide | Fichier d'exemple | Action inconnue (9) |

Aucune sortie de référence modifiée. Aucun changement de comportement.

Les scénarios d'échéance et les références restent provisoirement locaux,
en attendant leur intégration au filet de sécurité collectif (#109).
Sous Windows, `chmod 000` n'a pas d'effet : `demarrage-05-fichier-illisible` est rejoué,
mais ne teste pas le cas du fichier illisible.
