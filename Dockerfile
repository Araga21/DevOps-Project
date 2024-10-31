# Utiliser une image de base OpenJDK
FROM openjdk:17-jdk-alpine

# Exposer le port utilisé par l'application Spring Boot
EXPOSE 8082

# Copier l'artefact JAR généré par Maven dans le conteneur
ADD target/gestion-station-ski-1.0.jar app.jar

# Définir le point d'entrée pour exécuter l'application
ENTRYPOINT ["java", "-jar", "/app.jar"]
