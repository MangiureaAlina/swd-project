# Containerization & Delivery Audit

## 1. `Dockerfile` Configuration & Hygiene
- **Base Image (`eclipse-temurin:21-jre-jammy`):** Uses a pinned JRE-only image (no JDK compiler) to ensure reproducible builds and a minimal attack surface.
- **Least-Privilege Execution (`appuser`):** Creates a dedicated non-root system user (`UID 1001`) and switches via `USER appuser` before starting the application.
- **Explicit File Transfer (`COPY --chown`):** Copies `target/swd-web-app-*.jar` to `/app/app.jar` with ownership set in a single layer.
- **Clean Signal Handling (`CMD ["java", "-jar", "app.jar"]`):** Uses exec-form so the JVM runs as PID 1 and handles `SIGTERM` gracefully on shutdown.
- **Build Context Hygiene (`.dockerignore`):** Excludes `.env`, `.git/`, `.github/`, and `src/` so secrets and unused files never enter image layers.

## 2. `docker-compose.yml` Architecture & Dependability
- **Service Isolation (`web` & `db`):** Runs the Javalin web app (`swd-bank-app`, port `8080`) and PostgreSQL 16 (`swd-bank-db`, internal port `5432`) on an isolated bridge network.
- **Data Durability (`postgres_data`):** Attaches a named volume to `/var/lib/postgresql/data` so database state persists across `docker compose down` and rebuilds.
- **Health-Gated Startup:** Configures `pg_isready` on `db` and a TCP socket check (`/dev/tcp/localhost/8080`) on `web`, gating `web` startup on `db` `service_healthy`.
- **Fault Recovery & Secrets:** Applies `restart: on-failure` to both services and injects credentials from `.env` (git-ignored, templated via `.env.example`).

## 3. Reference Workflow Audit & CI/CD Integration (`.github/workflows/docker-build.yml`)
Following the audit of the reference `SorrentoMarina` workflow, five delivery patterns were integrated into `.github/workflows/docker-build.yml`:
- **Trigger Mechanism (`workflow_run`):** Listens for `Java CI` completion on `main` and gates execution on `conclusion == 'success'` so broken builds are never published.
- **Secrets Management:** Authenticates to Docker Hub via `docker/login-action` using repository secrets (`DOCKER_USERNAME` and a scoped Personal Access Token in `DOCKER_PASSWORD`).
- **Multi-Platform Support:** Uses Docker Buildx to build and push images for both `linux/amd64` and `linux/arm64` architectures.
- **Caching:** Accelerates builds with two cache layers — Maven dependencies (`~/.m2`) via `actions/cache` and Docker layers via Buildx GitHub Actions cache (`type=gha`).
- **Metadata Handling:** Uses `docker/metadata-action` to generate consistent OCI labels and image tags (`latest` and `1.0`) dynamically.

## 4. Anti-Patterns Avoided
- **No Hardcoded Secrets:** Database credentials and Docker Hub tokens are externalized in `.env` and GitHub Secrets rather than committed to source control.
- **No `:latest` Tags:** Both `eclipse-temurin:21-jre-jammy` and `postgres:16-alpine` use explicit version tags to avoid unpredictable upstream updates.
- **No `ADD` for Local Files:** Uses `COPY` instead of `ADD` to prevent unintended archive extraction or remote URL fetching.
- **No `root` Container Execution:** Runs the application process under `appuser` (`UID 1001`), preserving container isolation.
- **No `apt-get upgrade` Layer Bloat:** Avoids unpinned OS package upgrades in separate `RUN` layers that bloat image size and break build determinism.
- **No Shell-Form `CMD`:** Avoids wrapping the entrypoint in `/bin/sh -c`, ensuring signals reach the Java process directly.
