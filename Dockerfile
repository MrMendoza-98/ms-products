# ---- Build stage ----
FROM gradle:9.9.4-jdk21 AS build
WORKDIR /app

COPY settings.gradle build.gradle ./
COPY gradle ./gradle
COPY src/main ./src/main

RUN gradle bootJar --no-daemon

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
