# Multi-stage build for player-session-service (Epic 001).
# Build: docker compose build app  (context = backend/)

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
# keys/ (JWT RSA pair) монтируется томом; создаётся приложением при первом старте,
# либо вручную: java backend/tools/Keygen.java keys
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
