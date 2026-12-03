# Vérification

Document de référence des vérifications réalisées par le Responsable Qualité/Test (Marc-Raphaël) et l’équipe.

Les résultats des vérifications de l’équipe et du contrôle qualité indépendant sont consignés dans le tableau ci-dessous.

## Contrôle indépendant final

- **Date du contrôle final :** 27 octobre 2026
- **Commit vérifié :** `5d331a7` — mise à jour des vérifications indépendantes.
- **Résultat :** les scénarios vérifiés sont documentés dans le tableau ci-dessous. Les résultats observés et les conclusions du contrôle indépendant y sont consignés.

| Scénario | Récit(s) concerné(s) | Comportement attendu | Données utilisées | Résultat attendu | Résultat observé (auteur) | Conclusion (auteur) | Commit testé | Contrôle indépendant (Marc-Raphaël) |
|---|---|---|---|---|---|---|---|---|
| 1. Liste vide | US-04 | L'application indique clairement qu'aucune tâche n'est présente. | Démarrage sans aucune tâche ajoutée. | Message explicite « Aucune tâche enregistrée ». | Message affiché correctement, conforme (CA3), confirmé par Sofiane en revue. | Conforme | `a48ed26` (PR #51, fusionnée) | La liste vide est détectée et un message s’affiche. |
| 2. Ajout valide | US-01 | La tâche reçoit un identifiant et les valeurs par défaut attendues lorsque les informations facultatives sont omises. | Mode `--demo` ; titre : `Mettre à jour le guide de test` ; priorité et échéance laissées vides. | Identifiant unique, priorité Normale et aucune échéance. | Tâche créée avec l'ID 4, le titre saisi, la priorité Normale et aucune échéance. | Conforme pour ce scénario US-01, vérifié le 18/10/2026. | `56ecbf1` — Sofiane | Contrôle indépendant : ajout valide vérifié sur un clone propre. La tâche est créée avec un identifiant unique, le titre saisi, la priorité Normale et aucune échéance. Conforme. |
| 3. Titre invalide | US-01 | Un titre vide ou composé uniquement d'espaces est refusé sans ajout de tâche. | Nouvelle session `--demo` ; titre vide, puis titre composé de trois espaces ; annulation avec 0 et affichage de la liste. | Message d'erreur pour chaque titre invalide ; aucune tâche ajoutée ; retour au menu après annulation. | Message « Le titre est obligatoire » pour les deux saisies. Après annulation, la liste contient uniquement les tâches de démonstration ID 1 et 2. | Conforme pour ce scénario US-01, vérifié le 18/10/2026. | `56ecbf1` — Sofiane | Contrôle indépendant : testé sur un clone propre. Les titres vides et composés uniquement d'espaces sont refusés avec le message « Le titre est obligatoire ». Aucune tâche n'est ajoutée et, après annulation, l'application revient au menu et conserve uniquement les tâches de démonstration. Conforme. |
| 4. Liste de plusieurs tâches | US-04 | Toutes les tâches sont affichées avec l'ensemble de leurs informations. | Deux tâches de démonstration (titre, priorité, échéance, statut variés). | Les cinq champs de chaque tâche affichés clairement. | Affichage correct des cinq champs, lisible, conforme (CA1/CA2), confirmé par Sofiane en revue. | Conforme | `a48ed26` (PR #51, fusionnée) | Les tâches et leurs champs s’affichent. |
| 5. Tâche terminée | US-05 | Seul le statut de la tâche sélectionnée change ; une tâche déjà terminée est correctement signalée. | Tâche d'ID 2 existante ; appel de `terminer(2)` une première fois, puis une seconde fois. | Statut → Terminée avec confirmation ; second appel signale « déjà terminée » sans modification. | Statut changé correctement (CA1/CA2), seul le statut modifié (CA3), doublon détecté sans nouvelle modification (CA5), confirmé par Sofiane en revue. | Conforme | `1331c7a` (PR #52, fusionnée) | Conforme pour le comportement — le premier appel termine la tâche ; le second signale qu’elle est déjà terminée, sans nouvelle modification. Accents mal rendus dans le terminal. |
| 6. Identifiant inconnu | US-05, US-06, US-07, US-08, US-09 | L'application affiche un message et conserve les données existantes. | ID `999` (inexistant) et `abc` (non numérique) passés à `terminer()`. | Message d'erreur, aucune donnée modifiée. | Rejet correct des deux cas pour US-05 (CA4), confirmé par Sofiane en revue. La mention « US-06 à US-09 non codées » est historique ; les résultats actuels sont présentés dans les scénarios 7 et 8. | Conforme pour US-05 ; résultats actuels des US-06 à US-09 détaillés aux scénarios 7 et 8. | `1331c7a` (PR #52, fusionnée) | Fonctionnellement conforme pour US-05 — les identifiants 999 et abc sont rejetés ; les tâches existantes restent inchangées. Accents mal rendus dans le terminal. |
| 7. Priorité | US-02, US-06 | Les valeurs autorisées sont acceptées ; une valeur invalide est refusée sans modifier la priorité actuelle. | À l'ajout : `Élevée`, priorité vide, `basse`, puis `Urgente` corrigée en `Normale`. US-06, sur tâche existante d'ID 2 (priorité `Normale`) : saisie `Élevée`, puis `Urgente`. | Les trois priorités sont acceptées ; une saisie vide donne Normale ; une valeur invalide est refusée avec un message et peut être corrigée sans modifier incorrectement la priorité existante. | US-02 : tâches créées avec les priorités attendues ; `Urgente` déclenche une erreur, puis `Normale` permet la création. Titre conservé. US-06 : priorité changée avec confirmation (CA1/CA2) ; `Urgente` refusée avec message, priorité restée `Normale` (CA3/CA5) ; identifiants `99` et `abc` refusés (CA4). | Conforme pour US-02 et US-06 selon les résultats consignés par l'auteur. | US-02 : `56ecbf1` — Sofiane, 18/10/2026. US-06 : `5c12546` — Ahmed (PR #63, non fusionnée). | Contrôle indépendant : tests effectués sur un clone propre. Les priorités autorisées (Élevée, Normale et Basse) sont acceptées. La valeur invalide « Urgente » est refusée et peut être corrigée sans modifier incorrectement la priorité. Conforme. |
| 8. Échéance | US-03, US-07, US-08, US-09 | L'ajout, la modification et le retrait fonctionnent ; les dates valides sont acceptées, tandis que les formats incorrects et les dates impossibles sont refusés. | À l'ajout : `2026-10-25` ; échéance vide ; `2026-02-30` corrigée en `2026-02-28` ; `25/10/2026` suivi de `0` pour annuler. Pour US-08/US-09 : dates `2026-10-25`, `2026-10-28`, date impossible `2026-02-30`, format incorrect `28/10/2026`, identifiants `abc` et `99`. | Date valide ou passée acceptée ; saisie vide sans échéance ; erreur avec correction ou annulation ; aucune tâche partielle ni identifiant consommé par l'annulation. Une échéance retirée est affichée comme absente et les autres informations de la tâche restent inchangées. | US-03 : ID 3 avec échéance `2026-10-25` ; ID 4 sans échéance ; date impossible refusée puis ID 5 avec date passée `2026-02-28`, titre et priorité conservés. Mauvais format refusé ; annulation sans ajout, liste limitée aux ID 1 à 5. L'ajout suivant reçoit l'ID 6. US-08 : attribution et modification d'une échéance réussies ; `2026-02-30` et `28/10/2026` refusées. US-09 : retrait réussi ; échéance affichée comme « Aucune » ; titre, priorité, identifiant et statut conservés ; `abc` et `99` refusés avec un message d'erreur. | Conforme pour US-03, US-07, US-08 et US-09 selon les résultats consignés. | US-03 : `56ecbf1` — Sofiane, 18/10/2026. US-08 : `e330b50`. US-09 : `69e6f19`. | Contrôle indépendant : les tests de priorité et d’échéance sont consignés. Les dates valides sont acceptées, les dates impossibles et les formats incorrects sont refusés. L’attribution, la modification et le retrait d’une échéance fonctionnent. Après le retrait, l’échéance est affichée comme absente et les autres informations de la tâche restent inchangées. Les identifiants `abc` et `99` sont rejetés. |
| 9. Sauvegarde et redémarrage | US-10, US-12 | Toutes les informations sont retrouvées, y compris les identifiants, les statuts et les échéances absentes. | Le fichier de sauvegarde. | Les données sont sauvegardées dans le fichier et chargées au lancement du programme. | La sauvegarde et le chargement fonctionnent. | Conforme | PR #78 | Contrôle indépendant : sauvegarde et chargement des tâches vérifiés après redémarrage. Les identifiants, statuts et échéances sont conservés, y compris les échéances absentes. |
| 10. Ajout après rechargement | US-01, US-12 | La nouvelle tâche reçoit un identifiant distinct de ceux déjà chargés. | Le fichier de sauvegarde. | La nouvelle tâche reçoit un identifiant distinct des identifiants déjà présents dans le fichier de sauvegarde. | Les identifiants continuent selon le dernier identifiant dans le fichier de sauvegarde. | Conforme | PR #78 | Contrôle indépendant : l'ajout après rechargement conserve une séquence d'identifiants distincts de ceux déjà présents dans le fichier de sauvegarde. |
| 11. Fichier absent ou mal formé | US-13, US-14 | Fichier absent → démarrage avec liste vide ; fichier illisible (accès refusé) → message d'erreur et arrêt ; fichier mal formé → les lignes incorrectes sont ignorées. | Démarrage sans fichier de sauvegarde ; puis fichier mal formé ou illisible. | En l’absence de fichier, l’application démarre avec une liste vide et crée le fichier attendu. Si le fichier est illisible parce que l’accès est refusé, l’application affiche une erreur et s’arrête. Si le fichier est mal formé, les lignes incorrectes sont ignorées conformément à la décision de l’équipe. | Le programme crée un fichier `Sauvegarde.txt` en l’absence de fichier. Lorsque le fichier est illisible parce que l’accès est refusé, l’application affiche une erreur et s’arrête. Lorsque le fichier est mal formé, les lignes incorrectes sont ignorées. | Conforme selon les résultats observés pour les cas de fichier absent, illisible et mal formé. | PR #67 et PR #68 | Contrôle indépendant : le fichier absent entraîne le démarrage avec une liste vide et la création du fichier attendu ; l'accès refusé à un fichier illisible entraîne un message d'erreur et l'arrêt ; les lignes incorrectes d'un fichier mal formé sont ignorées. |
| 12. Échec d'écriture | US-11 | Une sauvegarde impossible est signalée comme un échec, sans message de réussite. | `--demo`, choix 5 vers quatre emplacements temporaires non accessibles en écriture : parent qui est un fichier, chemin qui est un dossier, dossier en lecture seule, fichier en lecture seule. | Message d'erreur clair, aucun message de réussite, retour au menu, tâches conservées en mémoire, fichier existant inchangé. | Dans les quatre cas, « Erreur : impossible de sauvegarder les tâches (…) » avec la raison en français ; aucun message de réussite ; « Afficher » montre encore les deux tâches ; le fichier protégé garde son contenu ; pas de plantage. | Conforme (CA1, CA2, CA3) | `e00add1` | Contrôle indépendant : tests effectués sur un clone propre. Les quatre cas d’échec de sauvegarde sont détectés et affichent un message d’erreur clair en français, sans message de réussite. Les tâches restent conservées en mémoire et le fichier existant demeure inchangé. Conforme. |

## Vérifications de Marc-Raphaël — US-07

| Vérification | Saisie | Résultat |
|---|---|---|
| Date valide | Tâche 1, `2026-10-20` | Acceptée |
| Date impossible | Tâche 1, `2026-02-30` | Refusée |
| Date passée | Tâche 2, `2026-10-05` | Acceptée |
| Identifiant inexistant | `99` | Erreur affichée |
| Identifiant non numérique | `abc` | Refusé |

## Vérifications de Mathieu — US-10 et US-11

Les tests ont été réalisés sous macOS. Les vérifications de l'US-11 ont été consignées avec le commit `e00add1` (20 octobre 2026). Les tests utilisent le mode `--demo`, qui charge les deux tâches de `donnees-test/exemple.txt`. Sans chemin en argument, la sauvegarde écrit `Sauvegarde.txt` dans le dossier de lancement ; un chemin donné en argument le remplace.

**Numéro du menu :** la sauvegarde correspond maintenant au choix 6 (« Sauvegarder les tâches »). Les tests historiques utilisaient le choix 5, car l'entrée « Modifier la priorité d'une tâche » n'existait pas encore. Les résultats ci-dessous n'ont pas été refaits avec le choix 6.

### US-10 — Sauvegarde normale

Le fichier produit a été comparé à `donnees-test/exemple.txt`. Les lignes « Identifiants » à « Statuts » détaillent cette comparaison ; ce ne sont pas des tests séparés.

| Vérification | Saisie | Résultat |
|---|---|---|
| Sauvegarde normale | `--demo`, choix 5 (historique) / 6 (menu actuel) | « Tâches sauvegardées avec succès. » |
| Contenu du fichier | `Sauvegarde.txt` après la sauvegarde | Fichier identique à `donnees-test/exemple.txt` : une ligne par tâche, au format `id;priorite;echeance;statut;titre` |
| Identifiants | Tâches 1 et 2 | `1` et `2` conservés |
| Titres | « Vérifier la sauvegarde du serveur », « Mettre à jour le guide utilisateur » | Conservés, accents compris |
| Priorités | Élevée, Normale | `ELEVEE`, `NORMALE` |
| Échéances | `2026-10-05` ; aucune échéance | `2026-10-05` ; champ vide pour la tâche 2 |
| Statuts | Terminée, À faire | `TERMINEE`, `A_FAIRE` |

La relecture du fichier au redémarrage est couverte par le scénario 9 : le contrôle indépendant (PR #78) confirme que les identifiants, les statuts et les échéances sont conservés, y compris les échéances absentes.

### US-11 — Échec de sauvegarde

Pour le cas du parent qui est un fichier, lancer `java -cp out taskflow.Main --demo data/bloque`, choisir 6 puis 0, ce qui crée le fichier `data/bloque`. Relancer ensuite avec `--demo data/bloque/Sauvegarde.txt` et choisir 6. Pour le chemin qui est un dossier, créer d'abord le dossier `un-dossier`. Les commandes `chmod` sont propres à macOS et Linux.

| Vérification | Saisie | Résultat |
|---|---|---|
| Parent qui est un fichier | `--demo data/bloque/Sauvegarde.txt`, choix 5 (historique) / 6 (menu actuel) | « Erreur : impossible de sauvegarder les tâches (« …/data/bloque » est un fichier et non un dossier). » ; aucune réussite |
| Chemin qui est un dossier | `--demo un-dossier`, choix 5 (historique) / 6 (menu actuel) | « Erreur : impossible de sauvegarder les tâches (le fichier « un-dossier » n'a pas pu être écrit). » ; aucune réussite |
| Dossier en lecture seule | Dossier temporaire `lecture-seule` en `chmod 555`, `--demo lecture-seule/Sauvegarde.txt`, choix 5 (historique) / 6 (menu actuel) | « Erreur : impossible de sauvegarder les tâches (accès refusé à « lecture-seule/Sauvegarde.txt »). » ; aucune réussite |
| Fichier en lecture seule | Fichier temporaire `protege.txt` en `chmod 444`, `--demo protege.txt`, choix 5 (historique) / 6 (menu actuel) | « Erreur : impossible de sauvegarder les tâches (accès refusé à « protege.txt »). » ; aucune réussite, contenu inchangé |
| Tâches conservées en mémoire | Après chaque échec, choix 3 (« Afficher les tâches ») | Les deux tâches de démonstration sont toujours affichées |
| Retour au menu | Après chaque échec | Le menu s'affiche de nouveau, sans plantage |

Dans le code actuel, `SauvegarderAction` n'affiche la réussite que si l'écriture se termine sans erreur ; sinon, `SauvegardeVue` affiche l'échec avec la raison fournie par `FichierTacheRepository`. Le contrôle indépendant de Marc-Raphaël (scénario 12) a confirmé ces résultats sur un clone propre.

## Vérification globale

**Responsable :** Marc-Raphaël Chehab  
**Date de vérification :** 27 octobre 2026

Cette vérification globale vise à valider le fonctionnement de l’application TaskFlow à travers un parcours complet. Elle complète les vérifications individuelles des scénarios et permet de confirmer la cohérence des fonctionnalités entre elles.

| Élément vérifié | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|
| Démarrage et affichage de la liste | L’application démarre et affiche les tâches présentes ou indique clairement qu’aucune tâche n’est enregistrée. | L’application démarre correctement et affiche la liste des tâches. | Conforme |
| Création d’une tâche | Une tâche valide est créée avec un identifiant unique et les valeurs par défaut appropriées. | La tâche est créée avec un identifiant unique, le titre saisi et les valeurs par défaut attendues. | Conforme |
| Modification de la priorité et de l’échéance | Les valeurs valides sont enregistrées et les valeurs invalides sont refusées sans altérer les données existantes. | Les modifications valides sont appliquées. Les valeurs invalides sont refusées et les informations existantes sont conservées. | Conforme |
| Terminaison d’une tâche | Seul le statut de la tâche sélectionnée change. Une tâche déjà terminée est signalée correctement. | Le statut de la tâche sélectionnée passe à « Terminée ». Une nouvelle tentative est signalée sans modification supplémentaire. | Conforme |
| Sauvegarde et rechargement | Les tâches et leurs informations sont conservées après sauvegarde et redémarrage. | Les tâches sont sauvegardées puis rechargées avec leurs identifiants, statuts, priorités et échéances. | Conforme |
| Chargement du fichier de sauvegarde (US-12) | L’application charge correctement les tâches enregistrées dans le fichier de sauvegarde au démarrage. | Le comportement observé ne correspond pas entièrement au comportement attendu. Toutefois, l’équipe a choisi de conserver ce fonctionnement selon sa décision de conception. | Non conforme — décision de l’équipe : comportement conservé. |
| Ajout après rechargement | La nouvelle tâche reçoit un identifiant distinct des identifiants déjà présents. | La nouvelle tâche reçoit un identifiant distinct, cohérent avec les données sauvegardées. | Conforme |
| Gestion des fichiers de sauvegarde | Le fichier absent, illisible ou mal formé est traité selon le comportement documenté au scénario 11. | Le fichier absent est géré correctement. L’accès refusé entraîne une erreur et l’arrêt de l’application. Les lignes incorrectes d’un fichier mal formé sont ignorées. | Conforme |
| Échec d’écriture | Une sauvegarde impossible affiche une erreur, sans message de réussite ni perte des tâches conservées en mémoire. | Une erreur est affichée lorsqu’une sauvegarde échoue. Aucun message de réussite n’est affiché et les tâches restent conservées en mémoire. | Conforme |

**Conclusion globale :** le parcours global confirme le fonctionnement cohérent des principales fonctionnalités de TaskFlow. Les tâches peuvent être créées, modifiées, terminées, sauvegardées et rechargées. Les erreurs de saisie et les situations d’échec de sauvegarde sont traitées conformément aux comportements attendus.

**Résultat final : Conforme, avec une non-conformité acceptée par décision de l’équipe concernant le chargement du fichier de sauvegarde.**

## Mini-projet 2 — Vérifications de la version 1.1.0

Les scénarios sont rejoués avec `verification/rejouer.sh` (voir `verification/README.md`) et comparés aux références produites avec `v1.0.0`. Numérotation des scénarios : section 8 de l'énoncé.

| Scénario | Récit(s) concerné(s) | Comportement attendu | Données utilisées | Résultat attendu | Résultat observé (auteur) | Conclusion (auteur) | Commit testé | Contrôle indépendant (Marc-Raphaël) |
|---|---|---|---|---|---|---|---|---|
| 2. Données de la version 1.0.0 | Issue #116 (volet B, §4.4) | Un fichier sauvegardé par la version 1.0.0 est rechargé puis sauvegardé sans perte ; un fichier existant mais vide est accepté. | `compatibilite-01-aller-retour` : fichier de 4 tâches produit par v1.0.0 (trois priorités, deux statuts, tâches avec et sans échéance, accents, titre contenant « ; »), puis affichage, sauvegarde et sortie. `compatibilite-02-fichier-vide` : `Sauvegarde.txt` existant de 0 octet, comme celui que crée v1.0.0 au premier démarrage, puis affichage et sortie. | Les quatre tâches s'affichent avec tous leurs champs et le fichier sauvegardé est identique au fichier initial. Le fichier vide donne « Aucune tâche enregistrée. » et reste vide. `stdout`, `stderr`, code de sortie et fichier final identiques aux références de v1.0.0. | `rejouer.sh` : 14 OK, 0 KO, 1 ignoré sur 15 scénarios (`demarrage-05-fichier-illisible`, `chmod 000` sans effet sous Windows), avec le code testé et avec v1.0.0. Fichier final de `compatibilite-01-aller-retour` identique octet par octet au fichier de départ enregistré dans Git (216 octets) ; les quatre tâches sont relues avec leurs identifiants, priorités, échéances, statuts et titres accentués. Fichier vide : liste vide, fichier final de 0 octet, code de sortie 0. Résultats identiques après la fusion de R8 (lecture du fichier), puis après celles de R6 (constantes du format) et R9 (démarrage). Tests sous Windows 11 (Git Bash), Java 21.0.6. | Conforme pour l'exécution avec `java -cp`. Non vérifié avec le JAR : à rejouer avec `rejouer.sh --jar` lorsque le JAR exécutable sera disponible. | `c00d057` (`main` `17887b8`, avec R6 et R9, et scénarios de compatibilité) — Mathieu, 2 décembre 2026 | À réaliser. |
