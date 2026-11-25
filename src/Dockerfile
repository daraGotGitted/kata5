FROM eclipse-temurin:27-jdk
LABEL authors="dara"

WORKDIR /app

COPY target/kata5-1.0-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]