# Containerization & Delivery Audit

## Container Hardening (`Dockerfile` & `.dockerignore`)
- **Base Image:** Uses fixed `eclipse-temurin:21-jre-jammy` (JRE-only, no `:latest` tag) for reproducible builds and smaller attack surface.
- **Build Hygiene:** `.dockerignore` excludes `.git/`, `.github/`, `.env`, `src/`, and intermediate JARs; `COPY` is used instead of `ADD`.
- **Non-Root Execution:** Runs as dedicated system user `appuser` (UID `1001`) instead of `root`.
- **Signal Handling:** Uses exec-form `CMD ["java", "-jar", "app.jar"]` so PID 1 receives `SIGTERM` directly on `docker stop`.

## Multi-Container Stack (`docker-compose.yml`)
- **Services:** Orchestrates `swd-bank-app` (port `8080`) and `swd-bank-db` (`postgres:16-alpine`, internal port `5432`) on an isolated bridge network.
- **Persistence & Health:** Persists database state in named volume `postgres_data`; gates `web` startup on `db` `service_healthy` (`pg_isready`).
- **Fault Recovery & Secrets:** Configures `restart: on-failure` on both services; externalizes credentials in `.env` (git-ignored) with `.env.example` as template.

## Comparison with Reference (`SorrentoMarina`)
- Replaces root Tomcat execution and host-dependent SQLite bind-mounts (`/tmp/sorrentodb.sqlite`) with non-root Javalin execution, managed PostgreSQL volumes, and health-gated startup.

## Automated Docker Hub CD (`.github/workflows/docker-build.yml`)
- Triggers via `workflow_run` only after `Java CI` succeeds on `main`.
- Authenticates with `DOCKER_USERNAME` and `DOCKER_PASSWORD` secrets and pushes `alinamangiurea/swd-web-app:latest` and `:1.0`.
