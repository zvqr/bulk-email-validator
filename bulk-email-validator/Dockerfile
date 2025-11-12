# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY bulk-email-validator/pom.xml .
COPY bulk-email-validator/src ./src
RUN mvn clean package -DskipTests

# Run stage  
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/bulk-email-validator-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]