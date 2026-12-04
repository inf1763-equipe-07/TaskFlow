# Construction du projet TaskFlow avec Maven

## 1. Objectif

Automatiser la construction de TaskFlow avec Maven afin
de disposer d'un environnement de développement commun,
reproductible et indépendant de la configuration Maven
personnelle de chaque membre de l'équipe.

## 2. Configuration du projet

- groupId : ca.inf1763.equipe07
- artifactId : taskflow
- version : 1.1.0-SNAPSHOT
- packaging : jar
- Java : 21
- Encodage : UTF-8
- Maven Wrapper : Maven 3.9.16

Le fichier pom.xml centralise les propriétés, les
dépendances, leurs versions et les plugins de construction.

Les sources Java sont désormais placées dans src/main/java,
conformément à la structure standard Maven.
La configuration temporaire sourceDirectory a été supprimée du pom.xml.

## 3. Maven Wrapper

Les fichiers suivants sont versionnés :

- mvnw : script Bash.
- mvnw.cmd : script Windows.
- .mvn/wrapper/maven-wrapper.properties :
  configuration de la version de Maven.

Le fichier mvnw possède le droit d'exécution (100755).

Le fichier .gitattributes garantit les fins de ligne
adaptées aux deux scripts.

Les dossiers target/ et logs/ sont exclus du suivi Git.

### Construction

Sous Git Bash, Linux ou macOS :

```bash
./mvnw clean package
```

Sous Windows avec l'invite de commandes :

```cmd
mvnw.cmd clean package
```

Le JDK 21 est nécessaire. Le Wrapper permet de construire
le projet sans installer Maven manuellement.

## 4. Dépendances

| Dépendance directe | Version | Scope | Rôle |
|---|---|---|---|
| logback-classic | 1.6.8 | compile | Journalisation |
| poi-ooxml | 6.0.0 | compile | Export Excel |
| log4j-to-slf4j | 2.26.1 | runtime | Redirection des journaux Log4j |

Les versions des dépendances et des plugins déclarés
sont fixées explicitement.

Le BOM Log4j permet d'aligner les versions de ses composants.

### Justification des versions — SemVer (§5.4)

La gestion sémantique des versions repose sur le format MAJOR.MINOR.PATCH :

- MAJOR : changements potentiellement incompatibles avec les versions précédentes.
- MINOR : ajout de fonctionnalités rétrocompatibles.
- PATCH : correction d'anomalies sans rupture de compatibilité.

Les versions retenues correspondent aux dernières versions stables
disponibles au lancement du mini-projet, le 25 novembre 2026.

| Bibliothèque | Version | Justification |
|---|---|---|
| Logback | 1.6.8 | Version stable du 19 novembre 2026. Version corrective de la branche 1.6, compatible avec SLF4J 2.0 et Java 21. |
| Apache POI | 6.0.0 | Version majeure stable du 22 octobre 2026. Elle introduit des changements potentiellement incompatibles avec la branche 5.x et nécessite Java 17 au minimum. Notre JDK 21 satisfait cette exigence. |
| Log4j | 2.26.1 | Version corrective stable publiée en juin 2026, intégrant des corrections de la version 2.26.0. Le BOM garantit l'alignement de ses composants. |

Maven Central affiche 3.0.0-beta2 comme version la plus récente de log4j-to-slf4j. Cependant, le suffixe beta indique une préversion. Nous retenons donc 2.26.1, dernière version stable au lancement du mini-projet, conformément à la section 5.4 de l'énoncé.

Les versions sont fixées explicitement dans le pom.xml pour garantir
la reproductibilité de la construction et éviter les mises à jour
automatiques potentiellement incompatibles.

Aucune dépendance SNAPSHOT, alpha, beta ou RC n'est utilisée.
Toute future mise à jour devra être suivie de vérifications de non-régression.

Sources officielles :

- [Semantic Versioning 2.0.0](https://semver.org/lang/fr/)
- [Logback - Release notes](https://logback.qos.ch/news.html)
- [Apache POI - History of Changes](https://poi.apache.org/changes.html)
- [Apache POI - Versioning](https://poi.apache.org/versioning.html)
- [Apache Log4j - Release notes](https://logging.apache.org/log4j/2.x/release-notes.html)

### Arbre des dépendances

Commande exécutée :

```bash
./mvnw dependency:tree
```

Résultat :

```text
+- logback-classic:1.6.8:compile
|  +- logback-core:1.6.8:compile
|  \- slf4j-api:2.0.19:compile
+- poi-ooxml:6.0.0:compile
|  +- poi:6.0.0:compile
|  |  +- commons-codec:1.23.0:compile
|  |  +- commons-math3:3.6.1:compile
|  |  \- SparseBitSet:1.3:compile
|  +- poi-ooxml-lite:6.0.0:compile
|  +- xmlbeans:5.4.1:compile
|  +- commons-compress:1.28.0:compile
|  |  \- commons-lang3:3.18.0:compile
|  +- commons-io:2.22.0:compile
|  +- curvesapi:1.08:compile
|  +- log4j-api:2.26.1:compile
|  \- commons-collections4:4.6.0:compile
\- log4j-to-slf4j:2.26.1:runtime
```

Les dépendances directes sont déclarées dans le pom.xml.

Les dépendances transitives sont récupérées automatiquement
par Maven. Par exemple, slf4j-api est apportée par
logback-classic sans déclaration directe.

Le scope compile rend une dépendance disponible à la
compilation et à l'exécution.

Le scope runtime rend une dépendance disponible à
l'exécution, sans être nécessaire à la compilation principale.

## 5. Gestion de Log4j

Apache POI introduit la dépendance transitive log4j-api.

Le pont log4j-to-slf4j permet de rediriger ses journaux
vers SLF4J, puis vers Logback.

L'arbre des dépendances ne contient ni log4j-core
ni log4j-slf4j2-impl.

### Journalisation Log4j et SLF4J

Apache POI utilise l'API Log4j (`log4j-api`) pour ses propres journaux.

Sans pont, Log4j ne trouve aucune implémentation et affiche un message dans la console.

La dépendance `log4j-to-slf4j` redirige les journaux Log4j vers SLF4J, puis vers Logback. L'application utilise ainsi une seule implémentation de journalisation.

Avec `logback.xml`, configuré avec un appender fichier seulement et le niveau INFO, les journaux ne s'affichent pas dans la console.

La validation avec le JAR doit confirmer que les messages d'Apache POI arrivent bien dans Logback.

## 6. Plugins Maven

| Plugin | Version | Rôle |
|---|---|---|
| Clean | 3.5.0 | Nettoyage des fichiers générés |
| Compiler | 3.16.0 | Compilation Java |
| Resources | 3.5.0 | Gestion des ressources |
| Surefire | 3.6.1 | Exécution des tests unitaires |
| JAR | 3.5.1 | Création du JAR simple |
| Shade | 3.6.2 | Création du JAR avec ses dépendances |

### JAR exécutable (volet D)

Le plugin Shade est rattaché à la phase `package` : `./mvnw clean package` produit, en plus du JAR simple, le JAR exécutable `target/taskflow-<version>-all.jar`, qui se lance avec `java -jar`.

| Élément de la configuration | Rôle |
|---|---|
| `<phase>package</phase>` + goal `shade` | Le JAR exécutable est construit à chaque `package`, sans commande supplémentaire |
| `shadedArtifactAttached` + classifier `all` | Le JAR simple est conservé ; le JAR exécutable porte le suffixe `-all` |
| `ManifestResourceTransformer` + `mainClass` | Écrit `Main-Class: taskflow.Main` dans le manifeste : `java -jar` sait quelle classe lancer |
| `Multi-Release: true` | `log4j-api` contient des classes propres à Java 9 et plus ; sans cette entrée, Java les ignorerait |
| `ServicesResourceTransformer` | Fusionne les fichiers `META-INF/services` des bibliothèques au lieu d'en garder un seul |
| Exclusions (`*.SF`, `*.DSA`, `*.RSA`, `module-info.class`, `MANIFEST.MF`) | Signatures et descripteurs propres à chaque bibliothèque, invalides une fois les classes réunies dans un seul JAR |

**Pourquoi Shade plutôt que maven-assembly-plugin (semaine 7).** L'énoncé (§6.1) accepte les deux. La recette `jar-with-dependencies` d'assembly copie les fichiers des bibliothèques les uns sur les autres : quand deux bibliothèques fournissent le même fichier, un seul est gardé. C'est le cas ici : `poi` et `poi-ooxml` déclarent toutes deux `META-INF/services/org.apache.poi.ss.usermodel.WorkbookProvider` (fabriques `.xls` et `.xlsx`). Avec assembly, l'une des deux serait perdue ; avec Shade, `ServicesResourceTransformer` les fusionne. Dans le JAR produit, le fichier contient bien `XSSFWorkbookFactory` et `HSSFWorkbookFactory`.

**Taille.** Le JAR simple fait environ 38 Ko ; le JAR exécutable environ 21 Mo, dont l'essentiel vient d'Apache POI et de ses dépendances (`poi-ooxml-lite`, `xmlbeans`, `commons-compress`…).

## 7. Vérifications réalisées

### Phase 1

Date : 1er décembre 2026.

Environnement : Windows, Git Bash, JDK 21.

| Vérification | Résultat |
|---|---|
| Construction Maven Wrapper | Réussie |
| Droit d'exécution de mvnw | Conforme |
| Fins de ligne des scripts | Conformes |
| Résolution des dépendances | Réussie |
| Non-régression console | 8 scénarios sur 8 conformes |
| Construction depuis un clone local neuf | BUILD SUCCESS |
| Compilation | 23 fichiers sources |
| Temps de construction du clone neuf | 2,962 secondes |

Les huit scénarios ont été rejoués avec les classes
compilées par Maven dans target/classes.

Les sorties console sont identiques aux références
de la version v1.0.0.

La construction depuis un clone neuf a été vérifiée
sans réutiliser les fichiers générés du projet initial,
avec le cache Maven local existant.

### Phase 2

Date : 2 décembre 2026.

Environnement : Windows, Git Bash, JDK 21.

| Vérification | Résultat |
|---|---|
| Déplacement des sources avec git mv | 26 fichiers, contenu inchangé |
| Structure standard Maven | Conforme |
| Construction Maven Wrapper | BUILD SUCCESS |
| Compilation | 26 fichiers sources |
| Temps de construction | 9,498 secondes |
| Construction depuis un clone local neuf | BUILD SUCCESS |
| Temps de construction du clone neuf | 10,833 secondes |
| Non-régression depuis le clone neuf | 14 OK, 0 KO, 1 ignoré sur 15 |
| Non-régression avec rejouer.sh | 14 OK, 0 KO, 1 ignoré sur 15 |

Le scénario du fichier illisible est ignoré sous Windows,
car chmod 000 ne bloque pas la lecture sur ce système.

## 8. Suivi de la migration

- Issue : #100
- Branche : build/100-migration-maven
- Commit initial : 10e634f

Phase 2 :

- Branche : build/100-migration-maven-phase2
- Déplacement des sources : c167827
- Adoption de la structure standard Maven : 66ef835

### Bilan au 3 décembre 2026

Travaux terminés :

- Validation du JAR exécutable (PR #128).
- Comparaison des tailles : JAR standard de 38 Ko et JAR autonome de 21 Mo (PR #128).
- Justification des versions selon SemVer (PR #136 et #137).
- Validation de la journalisation SLF4J et Logback (PR #107).
- Validation du pont Log4j vers SLF4J.
- Non-régression après intégration de la journalisation : 20 OK, 0 KO, selon les vérifications d'Ahmed sur le commit 6c030ff.

Travaux restant à compléter :

- Vérification des fonctionnalités d'export Excel.
- Confirmation de l'absence de messages Log4j dans la console lors d'un export.
- Construction et vérification du JAR final en version 1.1.0.

### Bilan au 4 décembre 2026

Travaux terminés :

- Export Excel US-15 et US-16 intégré et vérifié
  (PR #139 et #138).
- Export nominal, liste vide et échec d'export conformes
  aux scénarios 5 à 7 de docs/verification.md.
- Pont Log4j vers SLF4J validé : aucun message Log4j
  ni Apache POI dans la console pendant un export,
  contre 17 lignes DEBUG avant la PR #107.
- Non-régression sur main : 20 OK, 0 KO,
  selon les vérifications d'Ahmed sur le commit f055e83.
- Résultats documentés dans docs/verification.md (PR #149).

Travaux restant à compléter :

- Intégration de la correction de journalisation
  des exceptions (PR #148).
- Construction et vérification du JAR final 1.1.0.
- Vérification du JAR téléchargé depuis la Release
  v1.1.0 (scénario 4 de docs/verification.md).

### Vérification complémentaire du 4 décembre 2026

Environnement : Windows, Git Bash, OpenJDK 21.0.13.1.

- Construction Maven : BUILD SUCCESS.
- Compilation : 29 fichiers sources.
- Temps de construction : 19,280 secondes.
- Génération du JAR exécutable avec Maven Shade : réussie.
- Non-régression avec le JAR : 19 OK, 0 KO, 1 ignoré.
- Le scénario du fichier illisible est ignoré sous Windows
  en raison du comportement de chmod 000.

Vérification réalisée par Sofiane sur la base du commit 51c5c06.
