# Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal)
# All Rights Reserved. Proprietary and Intellectual Property of Pranjal Kumar Shukla.

# Multi-stage Dockerfile for Search Service
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
COPY shared shared
COPY crawler-service crawler-service
COPY search-service search-service
RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/search-service/target/search-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
