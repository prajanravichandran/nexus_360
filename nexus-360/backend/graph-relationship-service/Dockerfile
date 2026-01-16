FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/graph-relationship-service-1.0.0.jar app.jar

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "app.jar"]
