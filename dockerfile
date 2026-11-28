# Etapa 1: compilar y ejecutar pruebas con JDK 21
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
RUN chmod +x gradlew
COPY src ./src
RUN ./gradlew clean test classes --no-daemon

# Etapa 2: ejecutar con JRE 21
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/classes/java/main ./classes
ENTRYPOINT ["java", "-cp", "classes", "CentroControl"]