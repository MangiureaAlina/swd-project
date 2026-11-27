# 1. Explicit base image version (avoids unpredictable :latest builds)
FROM eclipse-temurin:21-jre-jammy

# 2. Explicit environment parameters and working directory
ENV PORT=8080
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
WORKDIR /app

# 3. Use COPY instead of ADD for explicit, predictable file transfer
COPY target/swd-web-app-*.jar app.jar

# 4. Least-privilege execution: create dedicated non-root user
RUN groupadd -r appgroup && useradd -r -g appgroup -u 1001 appuser && \
    chown -R appuser:appgroup /app

USER appuser

EXPOSE 8080

# 5. Exec-form entrypoint for proper OS signal handling (SIGTERM)
CMD ["java", "-jar", "app.jar"]
