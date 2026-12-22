FROM gradle:8.11.1-jdk21 AS build
WORKDIR /app
COPY build.gradle.kts settings.gradle.kts gradle.properties* ./
COPY gradle ./gradle
COPY src ./src
RUN gradle installDist --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/install/kotlin-spark-analytics-service ./
EXPOSE 8097
ENTRYPOINT ["./bin/kotlin-spark-analytics-service"]

