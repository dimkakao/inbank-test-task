
FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY target/*.jar /app/myapp.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/myapp.jar"]
