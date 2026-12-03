# Smart Environment Monitor — Tutorial

## 1. Introduction

The Smart Environment Monitor is a Java-based application that processes environmental sensor measurements, monitors temperature and humidity, detects abnormal conditions, and reports events using structured logging.

This tutorial explains how to build, execute, test, and analyze the application.

## 2. Project Architecture

The application consists of three main Java classes:

| Class | Responsibility |
|---|---|
| `Main.java` | Application entry point and sensor initialization |
| `Sensor.java` | Stores and validates sensor measurements |
| `SensorManager.java` | Analyzes sensor readings and detects abnormal conditions |

Additional components:

- `logback.xml`: Logging configuration.
- `SensorTest.java`: Unit tests for sensor functionality.
- `pom.xml`: Maven build and dependency configuration.
- `.pre-commit-config.yaml`: Automatic code quality checks.

## 3. Prerequisites

Install the following tools:

- Java Development Kit (JDK) 21
- Apache Maven
- Git
- Python and pre-commit

Verify the installations:

```bash
java -version
mvn -version
git --version
pre-commit --version
```

## 4. Build the Project

Navigate to the project directory:

```bash
cd smart-environment-monitor
```

Build the application:

```bash
mvn clean package
```

To execute the complete verification lifecycle:

```bash
mvn clean verify
```

This performs compilation, static code analysis, unit testing, and packaging.

## 5. Run the Application

Open the project in an IDE such as Visual Studio Code or IntelliJ IDEA.

Navigate to:

```text
src/main/java/fr/emse/environment/Main.java
```

Run the `main()` method.

The application initializes three environmental sensors and sends their measurements to the SensorManager for analysis.

## 6. Understand Sensor Validation

The Sensor class validates measurements before storing them.

Supported temperature range:

- Minimum: -50 °C
- Maximum: 100 °C

Supported humidity range:

- Minimum: 0%
- Maximum: 100%

Invalid measurements generate an `IllegalArgumentException`.

## 7. Understand Environmental Analysis

The SensorManager analyzes temperature and humidity readings.

Configured normal-condition thresholds:

| Measurement | Maximum normal threshold |
|---|---:|
| Temperature | 30 °C |
| Humidity | 70% |

When a measurement exceeds its threshold, the application generates a warning log.

For example, a temperature of 33.2 °C generates a high-temperature warning.

## 8. Run Unit Tests

Execute the automated tests:

```bash
mvn test
```

The tests are located in:

```text
src/test/java/fr/emse/environment/SensorTest.java
```

Run the complete verification process:

```bash
mvn clean verify
```

## 9. Static Code Analysis

The project uses Checkstyle to verify Java coding conventions.

Execute the verification lifecycle:

```bash
mvn clean verify
```

Check the output for Checkstyle violations.

## 10. Automatic Checks with Pre-commit

The project uses pre-commit hooks to automate code quality checks before Git commits.

Run all configured hooks manually:

```bash
pre-commit run --all-files
```

This allows code quality checks to be performed before submitting changes.

## 11. Generate JavaDoc Documentation

Generate API documentation:

```bash
mvn javadoc:javadoc
```

The generated HTML documentation is available at:

```text
target/reports/apidocs/index.html
```

Open it using:

```bash
xdg-open target/reports/apidocs/index.html
```

## 12. Git Version Control

Check modified files:

```bash
git status
```

Stage changes:

```bash
git add .
```

Create a commit:

```bash
git commit -m "Describe your changes"
```

Review the latest commit:

```bash
git log -1 --oneline
```

## 13. Conclusion

The Smart Environment Monitor demonstrates environmental sensor data processing, input validation, threshold-based anomaly detection, structured logging, automated testing, static code analysis, and software documentation.

The project provides a foundation for extending environmental monitoring systems with additional sensors and intelligent analysis capabilities.
