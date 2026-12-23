FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar app.jar

CMD ["java", "-cp", "app.jar", "com.example.App"]