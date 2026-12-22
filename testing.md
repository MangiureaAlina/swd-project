# Unit Testing Strategy (`testing.md`)

## 1. Overview & Tooling
Unit tests for `swd-web-app` are written using **JUnit 6.1.3** and **Mockito 5.24.0**, executed via `maven-surefire-plugin` (`3.2.5`) on **Java 21**. The test suite mirrors the production package structure under `src/test/java/com/swd/`.

## 2. Testable Components
- **`AccountService` (`src/main/java/com/swd/AccountService.java`):** Core business logic handling account creation, email validation (`commons-validator` / `commons-lang3`), deposits, withdrawals, overflow protection (`Math.addExact`), transaction history immutability, and average transaction statistics (`commons-math3`).
- **`AccountServiceTest` (`src/test/java/com/swd/AccountServiceTest.java`):** Covers happy paths, validation errors, boundary values, exception handling, and mocked interactions via Mockito 5.

## 3. Adherence to FIRST Principles
- **Fast:** All unit tests run completely in memory in milliseconds without starting Javalin or PostgreSQL.
- **Independent:** `@BeforeEach` creates a fresh `AccountService` instance before every test so state changes never leak across test methods.
- **Repeatable:** Fixed inputs and deterministic assertions ensure identical results locally and in GitHub Actions.
- **Self-validating:** Assertions (`assertEquals`, `assertThrows`, `assertTrue`) and Mockito `verify(...)` automatically report pass/fail status.
- **Thorough:** Tests validate normal operations as well as edge cases (`null`, blank, and invalid emails, negative initial balance, non-positive amounts, insufficient funds, exact-balance withdrawal to `0`, `Integer.MAX_VALUE` overflow, and unmodifiable history lists).

## 4. Mocking with Mockito 5
Mockito 5 (`mockito-junit-jupiter:5.24.0`) is configured in `pom.xml` to isolate unit tests from external dependencies. `mocksAccountServiceInteractionsWithMockito` demonstrates stubbing return values (`when(...).thenReturn(...)`) and verifying interactions (`verify(...)`) without executing real side effects.

## 5. CI/CD Integration
Tests run automatically in `.github/workflows/ci.yml` on every `push` and `pull_request` to `main`:
- Executes `mvn clean test` on `ubuntu-latest` with Temurin JDK 21 and Maven caching.
- Uploads `target/surefire-reports/` as the `test-results` artifact using `actions/upload-artifact@v4` (`if: always()`).
- Gates packaging and the downstream Docker build workflow on test success.
