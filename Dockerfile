# Stage 1: Build the JAR using Maven
FROM maven:3.9.6-eclipse-temurin-8 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -q -DskipTests

# Stage 2: Run the JAR
FROM eclipse-temurin:8-jre
WORKDIR /app
COPY --from=build /app/target/filings-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
