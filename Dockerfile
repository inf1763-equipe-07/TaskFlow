# Image de base : Java 21, environnement d'exécution seulement
FROM eclipse-temurin:21-jre

# Dossier de travail dans le conteneur
WORKDIR /app

# Copier l'artefact produit par ./mvnw clean package
COPY target/taskflow-1.2.0-SNAPSHOT-all.jar taskflow-1.2.0-S.jar

#Commande lancée au démarrage du conteneur
ENTRYPOINT ["java", "-Dstdout.encoding=UTF-8", "-jar", "taskflow-1.2.0-S.jar"]