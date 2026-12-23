# Bank Account Manager

[![Code Coverage](https://codecov.io/gh/MangiureaAlina/swd-project/branch/main/graph/badge.svg?token=9H7QNWN8IN)](https://codecov.io/gh/MangiureaAlina/swd-project)
[![Mutation Score](https://badge.pitest.org/api/v1/project/MangiureaAlina/swd-project.svg)](https://badge.pitest.org/api/v1/project/MangiureaAlina/swd-project)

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

* Run unit tests (JUnit 6.1.3 & Mockito 5.24.0): `mvn clean test`
* CI/CD pipeline audit: [CICD.md](CICD.md)
* Containerization & Docker Hub CD audit: [Docker.md](Docker.md)
* Unit testing strategy (FIRST principles & Mockito): [testing.md](testing.md)
* Code coverage report (JaCoCo): [coverage.md](coverage.md)
* Mutation testing report (PITest): [mutation.md](mutation.md)
