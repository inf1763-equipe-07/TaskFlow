# R7 — Suppression du code d'affichage dupliqué

## Diagnostic

| Élément | Description |
|---|---|
| Identifiant | R7 |
| Mauvaise odeur | Code dupliqué (Duplicate Code) |
| Version de référence | v1.0.0 (1e12c17) |
| Emplacement 1 | AjoutVue.java, afficherSucces(), lignes 28 à 33 |
| Emplacement 2 | AfficherVue.java, afficherListe(), lignes 24 à 28 |
| Problématique | Duplication des instructions d'affichage des tâches |
| Refactoring | Extract Method et mutualisation par héritage |

- Issue : #97
- Branche : refactor/R7-supprimer-duplication-affichage
- Pull Request : [#98](https://github.com/inf1763-equipe-07/TaskFlow/pull/98).

## Avant

Les deux vues répètent les mêmes instructions :

```java
afficher("Identifiant : " + tache.id());
afficher("Titre : " + tache.titre());
afficher("Priorité : " + tache.priorite().libelle());
afficher("Échéance : " +
        (tache.echeance() == null ? "Aucune" : tache.echeance()));
afficher("Statut : " + tache.statut().libelle());
```

## Après

Une nouvelle classe abstraite VueTache centralise
l'affichage des informations d'une tâche.

Les classes AjoutVue et AfficherVue héritent de VueTache
et utilisent la même méthode :

```java
afficherDetailsTache(tache);
```

La classe commune Vue reste inchangée.

## Bénéfices

- Suppression du code dupliqué.
- Centralisation de l'affichage des tâches.
- Réduction du risque d'incohérence entre les vues.
- Maintenance et évolution facilitées.
- Préservation de la classe commune Vue.

## Vérifications

Le refactoring a été réalisé en deux petits pas :

1. Création de VueTache et modification d'AjoutVue.
2. Modification d'AfficherVue.

Après chaque transformation :

- Compilation avec Java 21 réussie.
- Huit scénarios de non-régression rejoués.
- Aucune différence dans les sorties console avec diff.
- Aucune modification des sorties de référence.

### Scénarios rejoués

- 01-affichage.txt
- 02-ajout-valide.txt
- 03-erreurs.txt
- 04-modification.txt
- 05-echeance.txt
- 06-sauvegarde.txt
- 07-rechargement.txt
- 08-annulation.txt

Aucun changement de comportement observé.

Les références restent provisoirement locales.

Cette documentation sera intégrée à docs/refactoring.md
après la fusion de la PR #96.