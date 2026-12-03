# CI/CD Pipeline Audit (`Java CI`)

## 1. Workflow Triggers & Security (`on` & `permissions`)
- **Triggers:** Executes automatically on `push` and `pull_request` events targeting the `main` branch.
- **Least Privilege:** Restricts `GITHUB_TOKEN` to `contents: read`, preventing workflow jobs from modifying repository files or settings.

## 2. Pipeline Stages (`.github/workflows/ci.yml` — `build` job)
- **Environment (`runs-on: ubuntu-latest`):** Provisions a clean, ephemeral Ubuntu runner for every execution.
- **Stage 1 — `Check out source` (`actions/checkout@v4`):** Clones the exact commit snapshot into the runner workspace.
- **Stage 2 — `Set up Java 21` (`actions/setup-java@v4`):** Installs Eclipse Temurin JDK 21 and enables `cache: maven` (`~/.m2`) keyed on `pom.xml`.
- **Stage 3 — `Run tests` (`mvn clean test`):** Wipes previous build artifacts (`target/`) and executes all 6 JUnit 5 unit tests in `AccountServiceTest`.
- **Stage 4 — `Package application` (`mvn package -DskipTests`):** Compiles and packages the application into a runnable Fat JAR (`target/*.jar`) via `maven-shade-plugin`.
- **Stage 5 — `Upload application JAR` (`actions/upload-artifact@v4`):** Publishes `bank-account-app` (`target/*.jar`) and fails the job (`if-no-files-found: error`) if packaging did not produce an artifact.

## 3. Build Reproducibility Guarantees
- **Ephemeral Runners:** Every run starts in an isolated `ubuntu-latest` VM that is destroyed afterward, eliminating local machine state drift.
- **Pinned Toolchain & Actions:** Locks JDK distribution (`temurin`), version (`21`), and GitHub Actions major tags (`@v4`), while `mvn clean` prevents stale `.class` files from leaking into builds.
- **Safe Dependency Caching:** Caches only downloaded `~/.m2` libraries (not compiled project classes), ensuring source code is always rebuilt from scratch.

## 4. Code Quality & Release Gating
- **Automated Regression Gate:** `mvn clean test` verifies account validation, balance updates, and edge-case exceptions (`AccountServiceTest`) on every commit and PR.
- **Fail-Fast Delivery:** Any compilation error or failed test aborts the job before packaging, blocking artifact upload and preventing the downstream `Docker Build & Push` workflow from publishing broken images.
