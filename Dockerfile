# 1. Explicit JRE-only base image (avoids unpredictable :latest builds)
FROM eclipse-temurin:21-jre-jammy

# 2. Explicit environment parameters and working directory
ENV PORT=8080
WORKDIR /app

# 3. Least-privilege execution: create dedicated non-root user
RUN groupadd -r appgroup && useradd -r -g appgroup -u 1001 appuser

# 4. Use COPY instead of ADD for explicit, predictable file transfer
COPY --chown=appuser:appgroup target/swd-web-app-*.jar app.jar

USER appuser

EXPOSE 8080

# 5. Exec-form entrypoint for proper OS signal handling (SIGTERM)
CMD ["java", "-jar", "app.jar"]
