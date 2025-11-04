FROM maven:3.9.2-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
RUN chmod +x mvnw

RUN ./mvnw dependency:go-offline -B

COPY src ./src

ARG SPRING_PROFILE=dev
RUN ./mvnw clean package -DskipTests -P${SPRING_PROFILE}

FROM eclipse-temurin:11-jdk-jammy

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8081

ENV SPRING_PROFILES_ACTIVE=dev
ENV SPRING_DATASOURCE_USERNAME=credibanco_dev_user
ENV SPRING_DATASOURCE_PASSWORD=credibancoDev123*

ENTRYPOINT ["java","-jar","app.jar"]
