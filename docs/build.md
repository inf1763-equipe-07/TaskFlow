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

La structure src/taskflow est temporairement conservée
pour éviter les conflits avec les refactorings en cours.

Le déplacement vers src/main/java sera effectué dans
une deuxième phase de la migration Maven.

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

La validation à l'exécution reste à effectuer lors
de l'intégration de la journalisation et de l'export Excel.

## 6. Plugins Maven

| Plugin | Version | Rôle |
|---|---|---|
| Clean | 3.5.0 | Nettoyage des fichiers générés |
| Compiler | 3.16.0 | Compilation Java |
| Resources | 3.5.0 | Gestion des ressources |
| Surefire | 3.6.1 | Exécution des tests unitaires |
| JAR | 3.5.1 | Création du JAR simple |
| Shade | 3.6.2 | Création du JAR avec ses dépendances |

Le plugin Shade est préconfiguré dans pluginManagement,
mais n'est pas encore activé.

Son intégration et la validation du JAR exécutable
seront réalisées dans une contribution distincte.

## 7. Vérifications réalisées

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

## 8. Suivi de la migration

- Issue : #100
- Branche : build/100-migration-maven
- Commit initial : 10e634f

Travaux restant à compléter :

- Déplacement des sources vers src/main/java.
- Validation du JAR exécutable.
- Comparaison de la taille des JAR.
- Validation de la journalisation et du pont Log4j.
- Vérification des fonctionnalités d'export Excel.
- Justification finale des versions des bibliothèques.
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

La validation à l'exécution reste à effectuer lors
de l'intégration de la journalisation et de l'export Excel.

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

Travaux restant à compléter :

- Validation du JAR exécutable.
- Comparaison de la taille des JAR.
- Validation de la journalisation et du pont Log4j.
- Vérification des fonctionnalités d'export Excel.
- Justification finale des versions des bibliothèques.