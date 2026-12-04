# Smart Environment Monitor

A Java-based environmental monitoring application that analyzes temperature and humidity measurements from sensors, detects abnormal environmental conditions, and reports events using structured logging.

## 1. Project Overview

The Smart Environment Monitor is a small Java application developed to demonstrate object-oriented programming, sensor data validation, environmental threshold analysis, logging, automated testing, and static code analysis.

The application processes environmental readings from multiple sensors and identifies potentially abnormal conditions.

### Main Features

- Monitor temperature and humidity measurements.
- Validate sensor IDs and measurement ranges.
- Detect high temperature conditions.
- Detect high humidity conditions.
- Generate application logs using SLF4J and Logback.
- Handle invalid sensor data and null sensor references.
- Perform automated unit testing with JUnit 5.
- Enforce code quality using Checkstyle.
- Automatically execute quality checks through Git pre-commit hooks.

## 2. Technologies Used

| Technology | Version / Purpose |
|---|---|
| Java | 21 |
| Apache Maven | Build and dependency management |
| SLF4J | 2.0.17 – Logging API |
| Logback | 1.5.21 – Logging implementation |
| JUnit Jupiter | 5.11.4 – Unit testing |
| Maven Checkstyle Plugin | 3.6.0 – Static code analysis |
| Maven Surefire Plugin | 3.5.2 – Test execution |
| pre-commit | Automated Git hooks |

## 3. Project Structure

> New here? Follow the step-by-step [tutorial](docs/tutorials/tutorial.md).

```text
smart-environment-monitor/
│
├── config/
│   └── checkstyle/
│       └── checkstyle.xml
│
├── docs/
│   └── tutorials/
│       └── tutorial.md
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── fr/emse/environment/
│   │   │       ├── Main.java
│   │   │       ├── Sensor.java
│   │   │       └── SensorManager.java
│   │   │
│   │   └── resources/
│   │       └── logback.xml
│   │
│   └── test/
│       └── java/
│           └── fr/emse/environment/
│               └── SensorTest.java
│
├── .gitignore
├── .pre-commit-config.yaml
├── LICENSE
├── pom.xml
└── README.md
```

## 4. Application Architecture

The application consists of three main Java classes.

### Main.java

The application entry point.

- Creates a SensorManager instance.
- Initializes sample environmental sensors.
- Sends sensor measurements for analysis.
- Displays monitoring start and completion messages.

### Sensor.java

Represents an environmental sensor.

It stores:
- Sensor ID
- Temperature in Celsius
- Relative humidity in percentage

It validates the following measurement ranges:

| Measurement | Valid Range |
|---|---|
| Temperature | -50°C to 100°C |
| Humidity | 0% to 100% |

### SensorManager.java

Responsible for analyzing sensor measurements.

It applies the following thresholds:

| Condition | Threshold | Action |
|---|---|---|
| Normal temperature | 30°C or below | No warning |
| High temperature | Above 30°C | Warning log |
| Normal humidity | 70% or below | No warning |
| High humidity | Above 70% | Warning log |

## 5. Prerequisites

Before running the project, install:

- JDK 21 or later
- Apache Maven
- Git

Verify your installations:

```bash
java -version
mvn -version
git --version
```

## 6. Installation

Clone the repository:

```bash
git clone https://github.com/arifulatwork/smart-environment-monitor-todo.git
```

Navigate to the project:

```bash
cd smart-environment-monitor
```

Build the project:

```bash
mvn clean compile
```

## 7. Running the Application

Execute the application using the Maven Exec plugin:

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java \
-Dexec.mainClass=fr.emse.environment.Main
```

The application initializes three sample sensors and analyzes their temperature and humidity measurements.

## 8. Running Unit Tests

Execute the unit tests:

```bash
mvn test
```

Run the complete Maven verification lifecycle:

```bash
mvn clean verify
```

This executes the configured Checkstyle validation and unit tests.

### Current Unit Test Coverage

| Test class | Covers |
|---|---|
| `SensorTest` | construction with valid values; null / empty / blank ID rejected; invalid values rejected at construction; boundary values (-50, 100 for temperature, 0, 100 for humidity) accepted, values just outside rejected; `NaN` and infinity rejected; previous value kept when an update is rejected; rejected value shown in the exception message |
| `SensorManagerTest` | no warning for normal readings and exactly on the thresholds (30 C, 70%); one WARN for high temperature, one for high humidity, two when both; INFO result (normal / abnormal); null sensor throws and logs ERROR; DEBUG and TRACE messages; several sensors analyzed independently |
| `MainTest` | smoke test: the demo application runs end to end without failing |

`SensorManagerTest` checks the analysis behavior through the log events, captured
with an in-memory Logback `ListAppender`.

Run all tests with:

```bash
mvn test
```

## 9. Static Code Analysis

The project uses **Checkstyle** (via the Maven Checkstyle Plugin) to enforce coding standards.

- Tool configuration: [`config/checkstyle/checkstyle.xml`](config/checkstyle/checkstyle.xml)
- Maven integration: the `maven-checkstyle-plugin` block in [`pom.xml`](pom.xml)

### Install

No separate installation is needed: Maven downloads Checkstyle automatically.
You only need JDK 21+ and Apache Maven (see section 5).

### Run

```bash
mvn checkstyle:check
```

The analysis also runs automatically during `mvn verify` / `mvn test` (bound to the
`validate` phase) and on every commit through the pre-commit hook (section 11).
The build **fails** if any rule is violated. Source and test code are both analyzed.

### Rules enforced

| Category | Examples |
|---|---|
| Imports | no star imports, no unused / redundant imports |
| Naming | types, methods, constants, variables, parameters, packages |
| Layout | whitespace, braces required, line length (100), no tabs, no trailing spaces |
| Coding problems | final locals, no parameter reassignment, no inner assignments, utility classes not instantiable |
| Documentation | Javadoc required on public types and methods |
| Logging hygiene | `System.out` / `System.err` forbidden: use the SLF4J logger |

## 10. Logging

The application uses SLF4J (API) with Logback (implementation).
Configuration: [`src/main/resources/logback.xml`](src/main/resources/logback.xml)

- **Console**: INFO and above, short format.
- **File** `logs/monitor.log`: every level enabled by `LOG_LEVEL` (default `DEBUG`), with
  timestamp and thread, rotated daily or at 5 MB, 7 days kept. The `logs/` folder is git-ignored.
- Change the verbosity without editing code: `java -DLOG_LEVEL=TRACE -jar ...`
  (or `mvn exec:java -DLOG_LEVEL=TRACE ...`).

| Level | Where | What it reports |
|---|---|---|
| TRACE | `Sensor`, `SensorManager` | Fine-grained flow: each accepted measurement update, start of an analysis |
| DEBUG | `Sensor`, `SensorManager` | Sensor created, raw readings being analyzed |
| INFO | `Main`, `SensorManager` | Application start/end, analysis result per sensor (normal / abnormal) |
| WARN | `Sensor`, `SensorManager` | High temperature or humidity (with threshold); rejected out-of-range value or blank ID |
| ERROR | `Main`, `SensorManager` | Null sensor passed to the manager; sensor skipped because of invalid data (with stack trace) |

Messages use SLF4J `{}` placeholders and always carry the sensor ID, the value and,
where relevant, the threshold or valid range, so a log line is understandable on its own.

Example output (console):

```text
10:42:01 INFO  f.e.environment.Main - === SMART ENVIRONMENT MONITOR ===
10:42:01 INFO  f.e.e.SensorManager - Analysis completed for sensor SENSOR_01: all readings normal
10:42:01 WARN  f.e.e.SensorManager - High temperature detected on sensor SENSOR_02: 33.2 C (threshold 30.0 C)
10:42:01 WARN  f.e.e.SensorManager - High humidity detected on sensor SENSOR_02: 78.0% (threshold 70.0%)
10:42:01 ERROR f.e.environment.Main - Skipping SENSOR_04: invalid measurement (Invalid temperature: 150.0)
```

## 11. Code Documentation and Reference Documentation

All public classes and methods are documented with Javadoc comments (`@param`, `@return`,
`@throws`), and the package is described in
[`package-info.java`](src/main/java/fr/emse/environment/package-info.java).
Checkstyle fails the build if a public type or method has no Javadoc (section 9).

Generate the reference documentation (HTML):

```bash
mvn javadoc:javadoc
```

Then open `target/reports/apidocs/index.html` in a browser.

The Javadoc plugin is configured in [`pom.xml`](pom.xml) with all doclint checks enabled
and `failOnWarnings`, so incomplete or malformed documentation also fails the generation.
The generated HTML is not committed (`target/` is git-ignored).

## 12. Automatic Code Quality Checks

The project uses pre-commit hooks to automatically execute quality checks before Git commits.

Configuration:

```text
.pre-commit-config.yaml
```

Install the Git hook:

```bash
pre-commit install
```

Run all configured checks manually:

```bash
pre-commit run --all-files
```

The configured hooks include:

1. Maven Checkstyle
2. Maven Unit Tests

These checks help prevent commits containing code that fails the configured quality checks.

## 13. Git Workflow

Stage changes:

```bash
git add .
```

Commit changes:

```bash
git commit -m "Describe your changes"
```

The pre-commit hooks automatically execute before the commit is created.

## 14. Software License

This project is distributed under the MIT License.

See the [LICENSE](LICENSE) file for details.

## 15. Author

Developed as part of an academic software engineering project.

---

**Smart Environment Monitor — Monitoring environmental conditions through Java, automated testing, and code quality tools.**
