# Selenium Azure Quality Platform

Selenium 4 + Java test automation that runs in parallel on Selenium Grid, checks UI actions against an Azure SQL database, and (in later phases) blocks bad releases with a quality gate in Azure Pipelines and uses AI to classify test failures.

> **Status: Phase 3 in progress.** Framework, practice-site suite, failure evidence and local Grid setup are done. The inventory app (the system under test) and its UI + database tests are written; running them against Azure SQL is the current step. See the [roadmap](#roadmap).

## What exists today

| Part | What it does |
| --- | --- |
| **Test framework** (`src/`) | Page Object Model, `ThreadLocal` WebDriver for parallel runs, explicit waits only, config per environment (`-D` > environment variable > properties file) |
| **Practice-site suite** | UI tests against [the-internet.herokuapp.com](https://the-internet.herokuapp.com): login, checkboxes, dropdown, dynamic loading, add/remove elements |
| **WebDriver BiDi tests** | Capture JavaScript errors from the browser console; delay a background API call to test the page's loading state. BiDi (W3C standard) instead of raw CDP, so the tests do not depend on the exact Chrome version |
| **FailureCollector** | TestNG listener: for every failed test or setup method it saves the exception, stack trace, URL, browser version, console log and a screenshot to `target/failures.json` + `target/failures/*.png` (input for AI triage later) |
| **Inventory app** (`app/`) | Small Spring Boot app (login, product search, create/edit) on Azure SQL, with Flyway migrations and BCrypt passwords. The system under test from Phase 3 on |
| **Inventory UI + DB suite** | Selenium does the UI action, JDBC (`DbClient`) checks the row in Azure SQL, and the other way round for search. Unique test data per test, cleaned up afterwards |
| **Local Selenium Grid** | `grid/docker-compose.yml`: hub + Chrome nodes, image versions pinned to the Selenium client |

## Test suites

| Suite | Runs against | Tests | Measured |
| --- | --- | --- | --- |
| `testng.xml` (default) | Practice site | **16** (14 UI + 2 BiDi), 7 tagged `smoke` | 69.7 s, 85.9 s, 81.6 s, 81.0 s over 4 runs (local headless Chrome, 4 threads) |
| `testng-grid.xml` | Practice site on Selenium Grid | same 16, 8 threads | TODO: 1 node vs 4 nodes not measured yet (needs Docker) |
| `testng-inventory.xml` | Inventory app + Azure SQL | **7** (2 login + 5 UI/DB), 2 tagged `smoke` | TODO: not run yet (needs the Azure SQL database) |
| App web tests (`app/`, JUnit + MockMvc) | Controllers, templates, security, no DB | **8** | 7.7 s to 11.5 s |

Every test is in the `regression` group; critical paths are also in `smoke`. The practice site is a public demo outside our control: when it is slow, its tests time out at page load (FailureCollector shows this as identical renderer timeouts). That is one reason the project moves to its own app.

## How to run

Prerequisites: JDK 17+, Maven 3.9+, Google Chrome. Selenium Manager downloads the matching ChromeDriver. Commands are for PowerShell (quote `-D` arguments).

```powershell
# Practice-site suite, local Chrome (visible / headless)
mvn test
mvn test "-Dheadless=true"

# Same suite on a local Selenium Grid (Docker Desktop)
docker compose -f grid/docker-compose.yml up -d --scale chrome=4     # or --scale chrome=1
mvn test "-Dsuite=testng-grid.xml" "-Dexecution=grid" "-DgridUrl=http://localhost:4444" "-Dheadless=true"
docker compose -f grid/docker-compose.yml down

# Inventory app: its own fast tests (no database needed)
mvn -f app/pom.xml test

# Inventory app + UI/DB suite (needs Azure SQL, see app/db/create-db-users.sql)
. .\scripts\set-dev-env.ps1 -SqlServer <your-sql-server-name>    # prompts for passwords, saves nothing
cd app; mvn spring-boot:run                                       # terminal 1: app on http://localhost:8080
mvn test "-Denv=dev" "-Dsuite=testng-inventory.xml"               # terminal 2 (run set-dev-env there too)
```

Reports: `target/surefire-reports/index.html`. Failure evidence: `target/failures.json`, `target/failures/`.

## Project structure

```
src/main/java/com/vihini/qa/
  config/   ConfigManager                     -D > env var > config-{env}.properties
  driver/   DriverFactory, DriverManager       local Chrome or RemoteWebDriver; one driver per thread
            BrowserConsole, SlowNetwork        WebDriver BiDi: console capture, request delay
  db/       DbClient, ProductRow               JDBC checks against Azure SQL
  pages/    BasePage + practice-site pages     explicit waits; locators only in page objects
  pages/inventory/                             inventory app page objects
src/test/java/com/vihini/qa/
  base/ data/ listeners/                       BaseTest, TestDataFactory, FailureCollector
  ui/ bidi/ inventory/                         the test classes
src/test/resources/
  config-local (practice site), config-dev (app on localhost), config-staging (App Service)
  testng.xml, testng-grid.xml, testng-inventory.xml
app/                                           Spring Boot inventory app + its tests + DB user script
grid/                                          docker-compose.yml for the local Grid
scripts/                                       set-dev-env.ps1
```

## Design decisions

- **ThreadLocal WebDriver**: each parallel test gets its own browser session.
- **Explicit waits only**: implicit wait is zero; no `Thread.sleep` anywhere (the BiDi delay uses a scheduler).
- **No secrets in the repo**: passwords and DB credentials come only from environment variables (later Azure Key Vault). Properties files hold URLs and usernames. The one password in the repo is the practice site's public demo login.
- **Least-privilege database users**: the app (`inventory_app`) and the tests (`qa_tests`) each have their own Azure SQL user.
- **Independent tests**: unique SKUs per test, cleanup in `@AfterMethod(alwaysRun = true)`, so tests run in parallel and in any order.
- **BiDi over CDP**: CDP bindings are tied to a Chrome version (Chrome 159 was newer than any Selenium release); BiDi is a W3C standard.

## Roadmap

- [x] **Phase 1**: review and fix the starter framework; 5 login tests green
- [x] **Phase 2**: 9 more UI tests, TestDataFactory, FailureCollector, 2 BiDi tests, pinned local Grid
  - [ ] Measure the Grid suite with 1 node vs 4 nodes (needs Docker Desktop)
- [ ] **Phase 3**: own app + database tests *(in progress)*
  - [x] Inventory app (Spring Boot, Flyway, Spring Security) with 8 web tests
  - [x] DbClient + 7 inventory tests (2 login, 5 UI/DB), page objects for the app
  - [ ] Create Azure SQL, run the app and the inventory suite against it
- [ ] **Phase 4**: Azure Pipelines: Build → Deploy to staging slot → Test (Key Vault secrets) → swap to Production
- [ ] **Phase 5**: Selenium Grid on Azure Container Apps with KEDA autoscaling (0 to 8 nodes)
- [ ] **Phase 6**: quality gate script (pass rate, smoke tests) + Azure Load Testing performance gate
- [ ] **Phase 7**: AI failure triage with Azure OpenAI (`target/failures.json` → `triage-report.md`)
- [ ] **Phase 8**: architecture diagram, measured results, CI badge, flaky-test hardening
