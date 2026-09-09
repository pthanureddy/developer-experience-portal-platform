FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY . .
RUN chmod +x activity-service/mvnw \
    && activity-service/mvnw --batch-mode -f pom.xml -pl activity-service -am -DskipTests package

FROM eclipse-temurin:21-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && useradd --system --uid 10001 portal \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /workspace/activity-service/target/activity-service-*.jar app.jar
USER portal
EXPOSE 8081
HEALTHCHECK --interval=15s --timeout=3s --start-period=30s --retries=3 CMD ["curl", "--fail", "--silent", "http://localhost:8081/actuator/health/readiness"]
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
