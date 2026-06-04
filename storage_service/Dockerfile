FROM gradle:8.13-jdk21 AS build
WORKDIR /app

COPY settings.gradle build.gradle ./
COPY gradle ./gradle
COPY storage_service ./storage_service
RUN mkdir -p order_service

RUN gradle :storage_service:bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/storage_service/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]