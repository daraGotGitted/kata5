FROM eclipse-temurin:27-jdk
LABEL authors="Hugo Pérez Sosa"

WORKDIR /app

COPY target/kata5-1.0-SNAPSHOT.jar app.jar

EXPOSE 3005

ENTRYPOINT ["java", "-jar", "app.jar"]