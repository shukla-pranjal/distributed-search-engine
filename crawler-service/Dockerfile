# Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal)
# All Rights Reserved. Proprietary and Intellectual Property of Pranjal Kumar Shukla.

# Multi-stage Dockerfile for Crawler Worker Service (with Playwright Chromium)
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
COPY shared shared
COPY crawler-service crawler-service
COPY search-service search-service
RUN mvn clean install -DskipTests

FROM mcr.microsoft.com/playwright/java:v1.44.0-jammy
WORKDIR /app
COPY --from=builder /app/crawler-service/target/crawler-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
