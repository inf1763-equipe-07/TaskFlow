# Refactoring de TaskFlow — Mini-projet 2

Version de référence : v1.0.0 (1e12c17)

## 1. Tableau de diagnostic

| ID | Mauvaise odeur | Emplacement dans v1.0.0 | Problématique | Refactoring choisi |
|---|---|---|---|---|
| R1 | Méthode trop longue (Long Method) | src/taskflow/controleur/AjoutControleur.java — méthode ajouter(), lignes 19 à 79 | La saisie, la validation et la création sont regroupées dans une seule méthode, ce qui complique sa lecture et sa maintenance. | Extract Method |
| R2 | Code contient des commentaires inutiles | src/taskflow| Beaucoup de commentaires expliquent le fonctionnement de l'application ou des notes sur la séparation des travaux du premier projet , prenant de la place inutile dans le code.| Delete |
| R3 |  |  |  |  |
| R4 |  |  |  |  |
| R5 |  |  |  |  |
| R6 |  |  |  |  |
| R7 |  |  |  |  |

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
