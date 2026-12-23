 # Mutation Testing Report — `swd-project` (PITest)

## 1. Mutation Testing Configuration

I added **PITest (`org.pitest:pitest-maven`, version `1.30.2`)** together with **`pitest-junit5-plugin` (version `1.2.3`)** in `pom.xml` so PITest can discover and run my JUnit 5 tests.

How I configured it and why:
- **Target classes (`com.swd.*`)**: targets **`AccountService`**, which contains all the business logic of the app (email and balance validation, `deposit`, `withdraw`, unmodifiable transaction history, and average transaction amount calculation). **`com.swd.App`** is excluded via `<excludedClasses>` because it only sets up the Javalin web server routes (`/`, `/deposit`, `/withdraw`) and renders the HTML dashboard.
- **Target tests (`com.swd.*`)**: runs **`AccountServiceTest`**, which tests normal account operations, invalid email/amount rejections, overflow protection (`Integer.MAX_VALUE`), unmodifiable history, average calculation, and Mockito interactions.
- **Quality gates**: I set `mutationThreshold` to **80%** and `coverageThreshold` to **80%**. This guarantees the build fails if too many mutants survive, while keeping a realistic baseline as the project grows.
- **Execution settings**: `timeoutConstant` set to `5000` ms, `timeoutFactor` to `1.5`, and `verbose` enabled so I can inspect detailed output when debugging mutants.
- **Output formats**: HTML and XML reports generated in `target/pit-reports/` (I used `target/pit-reports/index.html` to inspect surviving mutants).
- **CI integration**: PITest runs automatically in `.github/workflows/ci.yml` via `mvn org.pitest:pitest-maven:mutationCoverage`.I updated .github/workflows/ci.yml to include a dedicated mvn org.pitest:pitest-maven:mutationCoverage step so every push enforces the 80% mutation gate.

 

## 2. Mutation Analysis

After completing the test fix on `swd-project`, the PITest results are:
- **Mutation score**: **100%**
- **Killed mutations**: **18**
- **Survived mutations**: **0**
- **Areas with low mutation coverage**: none — all analyzed classes reached 100%.

### What survived initially and how I fixed it
On the first PITest run, **1 mutant survived in `AccountService`** on the boundary check `if (initialBalance < 0)` inside the constructor.
- **Why it survived**: even though `AccountServiceTest` already tested negative balance (`-1` in `rejectsNegativeInitialBalance`) and positive balances (`100` in `setUp`, `250` in `createsAccountWithValidEmailAndBalance`), no test checked the exact boundary value **`0`**. When PITest mutated `initialBalance < 0` to `initialBalance <= 0`, all existing tests still passed.
- **How I fixed it**: I added **`constructorAllowsZeroInitialBalance()`** in **`AccountServiceTest`**, which creates an `AccountService` with `initialBalance = 0` and asserts both `getBalance()` and `getOwnerEmail()`.
- **Result**: after re-running `mvn org.pitest:pitest-maven:mutationCoverage`, that mutant was killed and the mutation score reached **100% (18/18 killed)**.

## 3. Mutation Score Improvement Plan

As I continue developing `swd-project`, I plan to keep the mutation score high by:
1. **Checking boundary values explicitly**: whenever a condition compares numbers (like `initialBalance < 0`, `amount <= 0`, or `amount > balance`), I will test right on the boundary (`0`, just below, and just above) so relational mutations cannot survive.
2. **Writing strict assertions**: checking exact return values, updated state (`balance`, `transactionHistory`), and thrown exceptions (`IllegalArgumentException`, `ArithmeticException`) instead of just verifying that a method runs without crashing.
3. **Keeping PITest in GitHub Actions**: running `mutationCoverage` in CI ensures new commits cannot silently lower the mutation score below the 80% gate.