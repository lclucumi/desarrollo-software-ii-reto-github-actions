# Etapa 1: compilación y ejecución de pruebas con JDK 21
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app

COPY gradlew gradlew.bat settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
COPY src ./src

# Normaliza saltos de línea (útil si se edita en Windows), da permisos y ejecuta pruebas + compilación
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew clean test classes --no-daemon

# Etapa 2: ejecución liviana solo con JRE 21 y las clases compiladas
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=builder /app/build/classes/java/main /app/classes

# Permite pasar los argumentos de la misión directamente en `docker run`
ENTRYPOINT ["java", "-cp", "/app/classes", "CentroControl"] 