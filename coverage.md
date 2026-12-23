 # Code Coverage Report — `swd-project` (JaCoCo)

## 1. Coverage Configuration

In `swd-project`, I configured **JaCoCo (`org.jacoco:jacoco-maven-plugin`, version `0.8.16`)** directly in `pom.xml` so that coverage is measured, reported, and enforced automatically both locally and in GitHub Actions (`.github/workflows/ci.yml`).

I used three executions, each with a specific role:
- **`prepare-agent`**: attaches the JaCoCo agent before the tests run so it can track which lines and branches of my code are actually executed.
- **`report`**: generates the HTML report (for me to inspect locally) and the XML report (`target/site/jacoco/jacoco.xml`), which GitHub Actions uploads to **Codecov**.
- **`check`**: enforces the quality gates during `mvn verify`. I enabled this so the build fails immediately if coverage drops below the required thresholds instead of only printing a warning.

The quality gate thresholds configured at the `PACKAGE` level are:
- **Line coverage (`LINE`)**: minimum **80%** (`0.80`)
- **Branch coverage (`BRANCH`)**: minimum **75%** (`0.75`)
- **Class coverage (`CLASS`)**: minimum **100%** (`1.0`)

### Why I excluded `**/App.class`
I added `<exclude>**/App.class</exclude>` in the plugin configuration because `App` is only the entry point (`main` method) that sets up the Javalin web server routes (`/`, `/deposit`, `/withdraw`) and renders the HTML dashboard, without holding business logic. Keeping it in the metric would artificially distort the coverage of the actual tested logic without adding meaningful test value.

I also updated .github/workflows/ci.yml to run mvn verify and upload target/site/jacoco/jacoco.xml to Codecov using CODECOV_TOKEN.

## 2. Coverage Analysis

After running `mvn clean verify` on `swd-project` (with `App.class` excluded), the results were:
- **Line coverage**: **100%**
- **Branch coverage**: **100%**
- **Classes with lowest coverage**: none among the included classes (all hit 100%).
- **Methods not covered by tests**: none among the included classes.

The main thing I noticed during this lab is that **100% line and branch coverage in JaCoCo does not automatically guarantee strong tests**. In `AccountService`, JaCoCo already showed 100% coverage, yet when I ran PITest afterwards, a mutant survived at the boundary `if (initialBalance < 0)` inside the constructor. Adding `constructorAllowsZeroInitialBalance()` in `AccountServiceTest` ensured that the exact boundary behavior for `0` is explicitly verified, not just executed.

## 3. Coverage Improvement Plan

To keep coverage useful as I add more features to `swd-project`:
1. **Keep the `check` gate active in CI**: every push runs `mvn verify` in GitHub Actions, so any new uncovered code is caught right away.
2. **Test new logic with edge cases from the start**: whenever I add new methods or validations (beyond `AccountService`), I will write tests for normal cases, invalid inputs, and boundary values instead of only aiming for 100% line execution.
3. **Always pair JaCoCo with PITest**: JaCoCo tells me *what code ran*, while PITest tells me *whether my assertions actually catch bugs*.
4. **Re-check the `App.class` exclusion**: if `App.java` ever grows beyond starting the app, I will move that logic into a service class and test it properly.