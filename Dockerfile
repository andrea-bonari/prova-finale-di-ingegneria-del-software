FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:25-jre-alpine
COPY --from=build /app/target/PSP27-1.0-SNAPSHOT-mesos-server.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]