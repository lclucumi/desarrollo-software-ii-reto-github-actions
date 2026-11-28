FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew build.gradle.kts settings.gradle.kts ./
COPY gradle/ gradle/
COPY src/ src/
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew --no-daemon clean test

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/classes/java/main/ ./
ENTRYPOINT ["java", "-cp", "/app", "CentroControl"]
