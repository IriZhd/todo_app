# Build stage
FROM gradle:7.4.2-jdk17 AS build
WORKDIR /app
COPY --chown=gradle:gradle . .
RUN gradle build --no-daemon -x test

# Run stage
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
COPY src/main/resources /app/resources
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]