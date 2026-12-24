## Stage 1: Build application using Maven
#FROM maven:3.9-eclipse-temurin-21 AS build
#
#WORKDIR /app
#
## Copy Maven configuration and source code
#COPY pom.xml .
#COPY src ./src
#
## Build Spring Boot JAR
#RUN mvn clean package -DskipTests


## Stage 2: Run application using Java 21
#FROM eclipse-temurin:21-jre
#
#WORKDIR /app
#
## Copy generated JAR from build stage
#COPY --from=build /app/target/*.jar app.jar
#
## Application port
#EXPOSE 9090
#
## Start application
#ENTRYPOINT ["java", "-jar", "app.jar"]


#FROM eclipse-temurin:21-jre
#
#WORKDIR /app
#
## Copy the JAR you created on Windows
#COPY target/*.jar app.jar
#
## Application port
#EXPOSE 9090
#
## Start application
#ENTRYPOINT ["java", "-jar", "app.jar"]



FROM eclipse-temurin:21-jre AS builder

WORKDIR /app

COPY target/*.jar application.jar

RUN java -Djarmode=tools -jar application.jar extract --layers

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/application/dependencies/ ./
COPY --from=builder /app/application/spring-boot-loader/ ./
COPY --from=builder /app/application/snapshot-dependencies/ ./
COPY --from=builder /app/application/application/ ./

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
