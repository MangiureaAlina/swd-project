# Bank Account Manager

A Java 21 Maven web application for a Software Dependability course project. It provides a small Javalin dashboard for viewing an account balance and average transaction amount, and for depositing or withdrawing funds. Account validation and transaction statistics use Apache Commons libraries.

## Run

Run the application with Maven:

```sh
mvn org.codehaus.mojo:exec-maven-plugin:3.3.0:java -Dexec.mainClass=com.swd.App
```

Open [http://localhost:8080](http://localhost:8080). The sample account is initialized with `owner@example.com` and a balance of 1000.

## Test

```sh
mvn clean test
```

See [CICD.md](CICD.md) for the automated build and artifact workflow.

## Containerization
See [Docker.md](Docker.md) for container architecture, security hardening, and Docker Hub CI/CD details.
