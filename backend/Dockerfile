# syntax=docker/dockerfile:1
# BuildKit: кэш /root/.m2 и отдельный слой по pom.xml — не качаем зависимости при каждой правке в src.
FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q -DskipTests dependency:resolve dependency:resolve-plugins

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q -T 1C -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# curl — для healthcheck в docker-compose
RUN apk add --no-cache curl \
    && addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/target/hotel-app-backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
