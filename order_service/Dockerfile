FROM gradle:8.13-jdk21 AS build
WORKDIR /app

COPY settings.gradle build.gradle ./
COPY gradle ./gradle
COPY order_service ./order_service
RUN mkdir -p storage_service

RUN gradle :order_service:bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/order_service/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]