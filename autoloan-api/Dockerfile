FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app
COPY pom.xml .
COPY autoloan-common ./autoloan-common
COPY autoloan-api ./autoloan-api
COPY autoloan-scoring/pom.xml ./autoloan-scoring/pom.xml

RUN mvn clean package -pl autoloan-api -am -DskipTests

FROM eclipse-temurin:21-jre

COPY --from=build /app/autoloan-api/target/autoloan-api-0.1.0-SNAPSHOT.jar app.jar

CMD ["java", "-jar", "app.jar"]