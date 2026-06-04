# Build Spring Boot jar
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY src ./src

ENV GRADLE_OPTS="-Dhttps.protocols=TLSv1.2,TLSv1.3"

RUN chmod +x gradlew && ./gradlew bootJar --no-daemon -x test

# Runtime
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
