FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app
COPY pom.xml .
COPY autoloan-common ./autoloan-common
COPY autoloan-scoring ./autoloan-scoring
COPY autoloan-api/pom.xml ./autoloan-api/pom.xml

RUN mvn clean package -pl autoloan-scoring -am -DskipTests

FROM eclipse-temurin:21-jre

COPY --from=build /app/autoloan-scoring/target/autoloan-scoring-0.1.0-SNAPSHOT.jar app.jar

CMD ["java", "-jar", "app.jar"]