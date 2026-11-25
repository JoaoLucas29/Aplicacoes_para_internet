# Etapa 1: compila com Maven (gera target/ideias-votos-api.jar e target/lib/*.jar)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# Etapa 2: só o JRE, rodando como usuário sem privilégios
FROM eclipse-temurin:17-jre
RUN useradd --system --uid 1001 app
WORKDIR /app
COPY --from=build /app/target/ideias-votos-api.jar app.jar
COPY --from=build /app/target/lib ./lib
USER app
# Dentro do container a API escuta na porta 80 (o compose publica 8081:80), como a versão PHP:
# é por isso que o SaaS continua chamando http://api/api sem nenhuma mudança.
ENV PORT=80
EXPOSE 80
CMD ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
