FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/frontend-0.0.1-SNAPSHOT.jar frontend.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "frontend.jar"]