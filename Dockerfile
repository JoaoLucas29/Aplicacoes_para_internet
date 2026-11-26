# Etapa 1: compila o .war com Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# Etapa 2: Tomcat 10.1 (Jakarta EE 10) servindo o app na raiz (/)
FROM tomcat:10.1-jdk17
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/ideias-votos-web.war /usr/local/tomcat/webapps/ROOT.war
