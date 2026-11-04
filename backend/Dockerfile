# ---- Etapa 1: compila o projeto ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B clean package -DskipTests

# ---- Etapa 2: imagem final, só com o Java e o .jar ----
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --no-create-home spring
COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar app.jar
USER spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
