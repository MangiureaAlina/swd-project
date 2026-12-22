# Bank Account Manager

- Java 21 + Maven + Javalin 6 web dashboard for account balance management .
- Input validation and transaction statistics implemented with Apache Commons.

## Run Locally (Maven)
- Build and run: `mvn clean package && java -jar target/swd-web-app-1.0-SNAPSHOT.jar`
- Access dashboard at `http://localhost:8080`.

## Run with Docker Compose
- Copy environment template: `cp .env.example .env`
- Start stack (`web` + `db`): `docker compose up -d --build`
- Stop stack: `docker compose down`

## Test & Documentation
- Run unit tests (JUnit 5): `mvn clean test`
- CI/CD pipeline audit: [CICD.md](CICD.md)
- Containerization & Docker Hub CD audit: [Docker.md](Docker.md)

## Testing
-Unit tests use JUnit 6.1.3 and Mockito 5.24.0 following the FIRST principles. See [testing.md](testing.md) for the full testing strategy and CI/CD integration details.
