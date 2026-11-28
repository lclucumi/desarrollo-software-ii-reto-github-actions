FROM eclipse-temurin:21-jdk AS build

WORKDIR /workspace
COPY . .
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew clean test

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=build /workspace/build/classes/java/main/ ./classes/
ENTRYPOINT ["java", "-cp", "/app/classes", "CentroControl"]
