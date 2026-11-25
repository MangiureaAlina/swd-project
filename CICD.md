# CI/CD Pipeline

This project uses GitHub Actions to verify and package the Java 21 Maven application. The workflow runs for pushes and pull requests targeting `main`. It checks out the source, installs the Temurin JDK 21 toolchain, runs `mvn clean test`, builds the JAR with `mvn package -DskipTests`, and uploads the resulting artifact for download from the workflow run.

GitHub-hosted runners are ephemeral: each job starts in a fresh environment and is discarded after completion. This limits state leaking between runs and ensures builds do not depend on modifications left by a previous job. The clean test step removes old build output before compiling and testing.

The setup-java action caches Maven dependencies to reduce repeated downloads and shorten builds. The cache stores dependencies, not the application’s build output, so the build still verifies the current source.

The workflow requests only `contents: read`, the minimum repository permission needed for checkout. It does not grant write access to repository contents or other resources. Versioned actions, isolated runners, tests before packaging, and explicit artifact upload make the pipeline easier to reproduce and review.
