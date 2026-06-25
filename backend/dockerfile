# Fase 1: Build
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copia il file POM per scaricare le dipendenze prima del codice
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia il resto del codice e compila
COPY src ./src
RUN mvn clean package -DskipTests

# Fase 2: Esecuzione
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copia il JAR dalla fase di build
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]