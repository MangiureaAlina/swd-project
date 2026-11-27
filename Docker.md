# Containerization & Multi-Container Architecture Report

## 1. Container Design & Security Hardening (`Dockerfile`)
The web application (`swd-web-app`) is packaged as a self-contained Fat JAR via `maven-shade-plugin` and containerized following strict Docker hygiene principles:
- **Deterministic Base Image:** Uses `eclipse-temurin:21-jre-jammy` instead of mutable `:latest` tags to guarantee reproducible builds and security patch predictability.
- **Least-Privilege Non-Root Execution:** A dedicated system group (`appgroup`) and user (`appuser`, UID `1001`) own `/app` and execute the JVM (`USER appuser`), verified via `docker exec swd-bank-app whoami`.
- **Clean Build Context (`.dockerignore`):** Excludes `.git/`, `.github/`, `.env`, `src/`, and intermediate build files, transferring only the shaded JAR via `COPY` (never `ADD`).
- **Graceful Signal Handling:** Uses exec-form `CMD ["java", "-jar", "app.jar"]` so PID 1 receives `SIGTERM` directly during container shutdown.

## 2. Multi-Container Orchestration & Resilience (`docker-compose.yml`)
The system orchestrates two isolated services on a private bridge network:
- **`web` (`swd-bank-app`):** Javalin 6 web service exposed on port `8080`, configured with `restart: on-failure` and a custom socket/HTTP `healthcheck`.
- **`db` (`swd-bank-db`):** PostgreSQL 16 (`postgres:16-alpine`) backed by a named persistent volume (`postgres_data:/var/lib/postgresql/data`) and a `pg_isready` healthcheck.
- **Startup Ordering & Secret Hygiene:** `web` uses `depends_on: db: condition: service_healthy` to prevent race conditions during database boot. Credentials are externalized into `.env` (excluded via `.gitignore`), with `.env.example` committed as a safe template.

## 3. Reference Comparison (`SorrentoMarina`) & Fault Testing
- **Comparison:** Unlike `SorrentoMarina` (which runs Tomcat as `root` and bind-mounts a host SQLite path `/tmp/sorrentodb.sqlite` that fails if uninitialized), our setup enforces non-root execution, uses a managed PostgreSQL container with a named volume, and gates startup on healthchecks.
- **Fault Simulation:** Stopping `db` or simulating a crash verifies `restart: on-failure` recovery while preserving state across `docker compose down` and `up` via `postgres_data`.

## 4. Automated CI/CD Image Publishing
`.github/workflows/docker-build.yml` triggers via `workflow_run` only after `Java CI` succeeds on `main`, building and pushing `alinamangiurea/swd-web-app:latest` and `:1.0` to Docker Hub using repository secrets (`DOCKER_USERNAME`, `DOCKER_PASSWORD`).
