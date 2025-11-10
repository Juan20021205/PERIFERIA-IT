FROM maven:3.9.2-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN chmod +x mvnw

RUN ./mvnw dependency:go-offline -B

COPY src ./src

ARG SPRING_PROFILE=qa
RUN ./mvnw clean package -DskipTests -P${SPRING_PROFILE}

FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

RUN apt-get update && apt-get install -y jq curl && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/target/*.jar app.jar
COPY scripts/healthcheck.sh /app/healthcheck.sh

RUN chmod +x /app/healthcheck.sh

EXPOSE 8081

ARG SPRING_PROFILE=qa
ENV SPRING_PROFILES_ACTIVE=${SPRING_PROFILE}
ENV JAVA_OPTS="-Xms256m -Xmx512m"
ENV TZ=America/Bogota

# ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
ENTRYPOINT ["java", "-jar", "app.jar"]
