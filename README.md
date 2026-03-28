# Selenium BDD Test Automation Framework

A production-grade test automation framework built with **Selenium WebDriver**, **Cucumber BDD**, **TestNG**, and **Allure Reports**. Demonstrates Page Object Model, parallel execution with ThreadLocal WebDriver, and CI/CD integration.

> Built as a portfolio project showcasing end-to-end QA automation skills.

---

## Tech Stack

| Tool | Purpose |
|------|---------|
| Java 17 | Programming language |
| Selenium 4.21 | Browser automation |
| Cucumber 7.18 | BDD framework (Gherkin syntax) |
| TestNG 7.10 | Test execution engine |
| Allure 2.27 | HTML reporting with screenshots |
| WebDriverManager | Automatic driver binary management |
| Maven | Build and dependency management |
| GitHub Actions | CI/CD pipeline |

---

## Project Architecture
```
selenium-bdd-framework/
├── src/
│   ├── main/java/com/automation/
│   │   ├── config/          # ConfigReader (Singleton)
│   │   ├── factory/         # DriverFactory (ThreadLocal WebDriver)
│   │   ├── pages/           # Page Objects (BasePage, LoginPage, etc.)
│   │   └── utils/           # Utilities (screenshots, helpers)
│   └── test/
│       ├── java/com/automation/
│       │   ├── hooks/           # Cucumber Before/After hooks
│       │   ├── runners/         # TestNG-Cucumber runner
│       │   └── stepdefinitions/ # Gherkin step implementations
│       └── resources/
│           ├── features/    # .feature files (Gherkin scenarios)
│           └── config/      # config.properties
├── testng.xml               # Parallel execution configuration
├── pom.xml                  # Maven dependencies
└── README.md
```

---

## Key Design Decisions

### ThreadLocal WebDriver
Each parallel thread gets an isolated browser instance via `ThreadLocal<WebDriver>` in `DriverFactory`. This prevents cross-thread contamination during parallel execution.

### Page Object Model (POM)
All page interactions are encapsulated in page classes. Tests never directly touch Selenium locators. If a UI element changes, only one file needs updating.

### Three-Layer Separation
- **Feature files** → define WHAT to test (business-readable)
- **Step definitions** → ORCHESTRATE the test (call page methods + assert)
- **Page objects** → define HOW to interact with the UI

### Config-Driven Execution
Browser, timeouts, headless mode, and base URL are externalized to `config.properties`. Any setting can be overridden via CLI: `mvn test -Dbrowser=firefox`

---

## How to Run

### Prerequisites
- Java 17+
- Maven 3.8+
- Chrome browser

### Run all tests
```bash
mvn clean test
```

### Run by tag
```bash
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@cart"
mvn test -Dcucumber.filter.tags="@negative"
```

### Run headless (for CI)
```bash
mvn test -Dheadless=true
```

### Run with a different browser
```bash
mvn test -Dbrowser=firefox
```

### Generate Allure report
```bash
mvn allure:serve
```

---

## Test Coverage

### Login Feature (4 scenarios)
- ✅ Successful login with valid credentials
- ✅ Locked out user error handling
- ✅ Invalid credentials error handling
- ✅ Missing credentials validation (data-driven)

### Products Feature (7 scenarios)
- ✅ Add single/multiple products to cart
- ✅ Remove product from cart
- ✅ Sort products (Name Z-A, Price low-high)
- ✅ Navigate to cart and verify contents
- ✅ Logout functionality

---

## Framework Features

- **Parallel Execution** — TestNG `data-provider-thread-count` runs multiple scenarios simultaneously
- **Auto Screenshot on Failure** — captured and attached to both Cucumber and Allure reports
- **Allure Reporting** — rich HTML reports with step-by-step breakdown and screenshots
- **WebDriverManager** — no manual chromedriver downloads, auto-detects browser version
- **CI/CD Ready** — headless mode, configurable via CLI, GitHub Actions workflow included

---

## Author

**Rose Mary Joseph**
QA Automation Engineer | Selenium · Java · TestNG · Cucumber · CI/CD
