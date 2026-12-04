# Selenium Azure Quality Platform

Selenium + Java test automation that runs in parallel on Selenium Grid in Azure, blocks bad releases with a quality gate in Azure Pipelines, and uses AI to explain test failures.

> Status: Week 1 – framework foundation. Built step by step; see the roadmap below.

## Tech stack

| Layer | Tool |
| --- | --- |
| Language and build | Java 17, Maven |
| UI automation | Selenium 4, Page Object Model |
| Test runner | TestNG (parallel methods, `smoke` / `regression` groups) |
| Browser infrastructure | Selenium Grid 4 (Docker locally, Azure Container Apps in the cloud) |
| CI/CD | Azure Pipelines (coming in Week 3) |

## Project structure

```
src/main/java/com/vihini/qa/
  config/   ConfigManager      settings per environment (-Denv=local|staging)
  driver/   DriverFactory      local Chrome or RemoteWebDriver on a Grid
            DriverManager      one WebDriver per thread (ThreadLocal)
  pages/    BasePage           explicit waits and shared actions
            LoginPage, SecureAreaPage
src/test/java/com/vihini/qa/
  base/     BaseTest           browser per test method
  ui/       LoginTests         5 login tests
src/test/resources/
  config-local.properties, config-staging.properties, testng.xml
grid/       docker-compose.yml local Selenium Grid
```

## How to run

Prerequisites: JDK 17+, Maven 3.9+, Google Chrome. Selenium Manager downloads the matching ChromeDriver automatically.

```bash
# Local Chrome, visible browser
mvn test

# Local Chrome, headless
mvn test -Dheadless=true

# On a local Selenium Grid (Docker)
docker compose -f grid/docker-compose.yml up -d
mvn test -Dexecution=grid -DgridUrl=http://localhost:4444
```

Reports: `target/surefire-reports/index.html`

## Design decisions

- **ThreadLocal WebDriver:** each parallel test has its own browser session.
- **Explicit waits only:** implicit wait is zero; no `Thread.sleep`.
- **Config per environment:** URLs in properties files; secrets only from environment variables.
- **Page Object Model:** locators live in page classes, never in tests.

## Roadmap

- [x] Week 1 – Framework foundation, 5 login tests
- [ ] Week 2 – Full test set, JDBC tests, failure evidence, local Grid
- [ ] Week 3 – App on Azure App Service, Azure SQL, Key Vault, pipeline
- [ ] Week 4 – Grid on Azure Container Apps with KEDA, quality gate
- [ ] Week 5 – Azure Load Testing, AI failure triage
- [ ] Week 6 – Documentation, flaky-test hardening

Practice app until Week 3: [the-internet.herokuapp.com](https://the-internet.herokuapp.com) (public demo credentials).
