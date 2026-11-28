# Etapa 1: compilar y ejecutar pruebas
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY . .
RUN chmod +x gradlew && ./gradlew clean build --no-daemon

# Etapa 2: ejecutar la aplicación
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/build/classes/java/main ./classes
ENTRYPOINT ["java", "-cp", "classes", "CentroControl"]