# Stage 1 — Build the JAR
FROM maven:3.9.5-eclipse-temurin-17-focal AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# Stage 2 — Run the JAR
FROM eclipse-temurin:17-jre-focal
WORKDIR /app
COPY --from=build /app/target/price-ingester-1.0.0.jar app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]