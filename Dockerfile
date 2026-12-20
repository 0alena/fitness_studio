FROM maven:3.9.9-eclipse-temurin-17 AS builder

WORKDIR /app

COPY pom.xml .
COPY src ./src
COPY test ./test

RUN mvn clean package -DskipTests

FROM tomcat:10.1-jdk17-temurin AS web

COPY --from=builder /app/target/fitness-studio-1.0-SNAPSHOT-web.war /usr/local/tomcat/webapps/fitness-studio.war

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=builder /app/target/fitness-studio-1.0-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]