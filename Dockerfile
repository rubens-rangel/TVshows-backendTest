# Build no container (não exige mvn package no host antes do docker build)
FROM eclipse-temurin:25-jdk-alpine AS build
RUN apk add --no-cache maven
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package \
    && mv target/*.jar /app/app.jar

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/app.jar app.jar
EXPOSE 9012
ENTRYPOINT ["java", "-jar", "app.jar"]
