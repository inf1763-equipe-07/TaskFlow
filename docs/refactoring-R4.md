# R4 — Séparation des responsabilités de la sauvegarde

## Diagnostic

| Élément | Description |
|---|---|
| Identifiant | R4 |
| Mauvaise odeur | Mélange de responsabilités |
| Version de référence | v1.0.0 (1e12c17) |
| Emplacement | src/taskflow/persistance/FichierTacheRepository.java, classe FichierTacheRepository, méthode sauvegarder(), lignes 25 à 43 |
| Problématique | La méthode prépare le contenu texte des tâches et écrit ce contenu dans le fichier |
| Refactoring | Extract Method |

- Issue : [#93](https://github.com/inf1763-equipe-07/TaskFlow/issues/93)
- Branche : refactor/R4-simplifier-sauvegarde
- Pull Request : [#103](https://github.com/inf1763-equipe-07/TaskFlow/pull/103)

## Avant

La méthode sauvegarder() construit elle-même le texte à écrire,
puis écrit le fichier :

```java
public void sauvegarder(List<Tache> taches) throws IOException {
    StringBuilder texte = new StringBuilder();
    for (Tache tache : taches) {
        texte.append(versLigne(tache)).append('\n');
    }
    try {
        // création du dossier, écriture en UTF-8 et gestion des erreurs
    }
}
```

## Après

La préparation du contenu est extraite dans une méthode privée
serialiserTaches(). La méthode sauvegarder() obtient le texte
à écrire, puis s'occupe seulement de l'écriture du fichier :

```java
public void sauvegarder(List<Tache> taches) throws IOException {
    String texte = serialiserTaches(taches);
    try {
        // création du dossier, écriture en UTF-8 et gestion des erreurs (inchangées)
    }
}

private static String serialiserTaches(List<Tache> taches) {
    StringBuilder texte = new StringBuilder();
    for (Tache tache : taches) {
        texte.append(versLigne(tache)).append('\n');
    }
    return texte.toString();
}
```

## Bénéfices

- Chaque méthode a une seule responsabilité : préparer le contenu ou écrire le fichier.
- Le format des données est préparé à un seul endroit (serialiserTaches() et versLigne()).
- La journalisation prévue au volet C (sauvegarde réussie, échec) pourra être ajoutée dans sauvegarder() sans toucher à la préparation du contenu.
- Conservation du format, de l'ordre des tâches, des séparateurs, des retours à la ligne, de l'encodage UTF-8, de la création des dossiers et des messages d'erreur.

## Vérifications

| Commit | Transformation | Vérification |
|---|---|---|
| e4ef4d4 | Extraction de la préparation du contenu dans serialiserTaches() | 11/11 identiques |
| e0e458c | Déplacement de serialiserTaches() en fin de classe, pour éviter un conflit avec la PR #102 | 11/11 identiques |

- Compilation avec Java 21 réussie.
- Références produites avec la version de l'étiquette v1.0.0, compilée à partir de `git archive v1.0.0`, puis rejouées deux fois pour confirmer qu'elles sont stables.
- Après le refactoring, `diff -r` entre les références et les nouvelles sorties n'affiche aucune ligne : sortie console, sortie d'erreur et fichier sauvegardé.
- Les fichiers sauvegardés sont comparés octet par octet avec `cmp` : ils sont identiques.
- Aucune sortie de référence modifiée.

### Scénarios rejoués

| Scénario | Données de départ | Comportement vérifié |
|---|---|---|
| 01-affichage | fichier d'exemple v1.0.0 | Affichage de la liste |
| 02-ajout-valide | fichier absent | Ajout avec priorité et échéance |
| 03-erreurs | fichier d'exemple v1.0.0 | Choix, titre, priorité, date et identifiant invalides; tâche déjà terminée |
| 04-modification | fichier d'exemple v1.0.0 | Modification de la priorité et du statut |
| 05-echeance | fichier d'exemple v1.0.0 | Définir, retirer et refuser une échéance |
| 06-sauvegarde | fichier absent | Sauvegarde de deux tâches (accents, « ; » dans le titre, tâche sans échéance) |
| 07-rechargement | fichier d'exemple v1.0.0 | Rechargement puis nouvelle sauvegarde : fichier identique à l'original |
| 08-sauvegarde-sous-dossier | fichier absent | Création des dossiers nécessaires |
| 09-echec-parent-est-un-fichier | mode --demo | Message « est un fichier et non un dossier » |
| 10-echec-cible-est-un-dossier | mode --demo | Message « accès refusé » |
| 11-demo-sauvegarde | mode --demo | Sauvegarde des deux tâches de démonstration |

Aucun changement de comportement observé.

Les scénarios et les références restent provisoirement locaux,
en attendant leur intégration au filet de sécurité collectif.

Cette documentation sera intégrée à docs/refactoring.md
après la fusion de la PR #96.
