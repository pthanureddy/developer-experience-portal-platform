FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY . .
RUN chmod +x catalog-service/mvnw \
    && catalog-service/mvnw --batch-mode -f pom.xml -pl catalog-service -am -DskipTests package

FROM eclipse-temurin:21-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && useradd --system --uid 10001 portal \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /workspace/catalog-service/target/catalog-service-*.jar app.jar
USER portal
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=3s --start-period=30s --retries=3 CMD ["curl", "--fail", "--silent", "http://localhost:8080/actuator/health/readiness"]
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
