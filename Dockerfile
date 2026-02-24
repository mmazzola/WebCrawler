FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml ./
COPY src ./src
RUN mvn -q -DskipTests package

FROM mcr.microsoft.com/playwright/java:v1.41.0-jammy
WORKDIR /app

ENV STATE_DIR=/data
ENV CHECK_INTERVAL_HOURS=6
ENV DISABLE_EMAIL=false
ENV DISABLE_HEADLESS=false
ENV TO_EMAIL=alessandra.becattini@gmail.com
ENV FROM_EMAIL=onboarding@resend.dev

COPY --from=build /app/target/job-crawler-1.0-SNAPSHOT.jar /app/job-crawler.jar

CMD ["java", "-jar", "/app/job-crawler.jar"]
