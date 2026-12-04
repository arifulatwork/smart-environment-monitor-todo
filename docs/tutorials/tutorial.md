# Smart Environment Monitor — Tutorial

This tutorial takes you from a fresh clone to a working, tested and documented build, then
shows you how to extend the application. It takes about 20 minutes.

**You will learn how to:**

1. build and run the application;
2. read its log output and change the log level;
3. run the unit tests and add a new one;
4. see the static analysis and the pre-commit hook catch a mistake;
5. generate the API documentation;
6. add a new sensor reading and a new rule.

## 1. Prerequisites

| Tool | Version | Check |
|---|---|---|
| JDK | 21 or later | `java -version` |
| Apache Maven | 3.9 or later | `mvn -version` |
| Git | any | `git --version` |
| pre-commit (optional, for step 6) | any | `pre-commit --version` |

Install pre-commit with `pip install pre-commit`.

## 2. Get the code and build it

```bash
git clone <repository-url>
cd smart-environment-monitor
mvn clean verify
```

`mvn clean verify` compiles the code, runs the static analysis (Checkstyle), runs all unit
tests and builds the jar. It ends with:

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 48, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The first run downloads the dependencies, so it needs an internet connection.

## 3. Run the application

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=fr.emse.environment.Main
```

(or run `Main.main()` from your IDE). The demo creates four sensors and analyzes them:

| Sensor | Temperature | Humidity | Expected result |
|---|---:|---:|---|
| `SENSOR_01` | 24.5 °C | 55% | normal |
| `SENSOR_02` | 33.2 °C | 78% | **two warnings**: high temperature and high humidity |
| `SENSOR_03` | 27.0 °C | 62% | normal |
| `SENSOR_04` | 150 °C | 50% | **rejected**: outside the valid range, logged as an error |

You should see output like this:

```text
INFO  f.e.environment.Main - === SMART ENVIRONMENT MONITOR ===
INFO  f.e.e.SensorManager - Analysis completed for sensor SENSOR_01: all readings normal
WARN  f.e.e.SensorManager - High temperature detected on sensor SENSOR_02: 33.2 C (threshold 30.0 C)
WARN  f.e.e.SensorManager - High humidity detected on sensor SENSOR_02: 78.0% (threshold 70.0%)
INFO  f.e.e.SensorManager - Analysis completed for sensor SENSOR_02: abnormal conditions found
INFO  f.e.e.SensorManager - Analysis completed for sensor SENSOR_03: all readings normal
WARN  f.e.e.Sensor - Sensor SENSOR_04: temperature 150.0 C rejected (valid range -50.0 to 100.0)
ERROR f.e.environment.Main - Skipping SENSOR_04: invalid measurement (Invalid temperature: 150.0)
INFO  f.e.environment.Main - === MONITORING COMPLETED ===
```

## 4. Understand the code

| Class | Responsibility |
|---|---|
| `Main` | Demo entry point: creates sensors and asks the manager to analyze them |
| `Sensor` | Holds an ID, a temperature and a humidity; rejects invalid values |
| `SensorManager` | Compares readings with the thresholds and logs the result |

Validation rules (`Sensor`; an invalid value throws `IllegalArgumentException`):

| Measurement | Valid range |
|---|---|
| Temperature | -50 °C to 100 °C |
| Humidity | 0% to 100% |
| Sensor ID | not null, not blank |

`NaN` is also rejected.

Normal-condition thresholds (`SensorManager`; a warning is logged only when the value is
**strictly above** the threshold):

| Measurement | Maximum normal value |
|---|---:|
| Temperature | 30 °C |
| Humidity | 70% |

## 5. Read and control the logs

The application uses SLF4J with Logback (`src/main/resources/logback.xml`).

| Level | Meaning in this project |
|---|---|
| TRACE | each accepted value update, start of an analysis |
| DEBUG | sensor created, readings being analyzed |
| INFO | start/end of the demo, analysis result per sensor |
| WARN | high temperature or humidity, rejected values |
| ERROR | null sensor, sensor skipped because of invalid data |

The console shows INFO and above. A fuller log, with timestamps and thread names, is
written to `logs/monitor.log`. Run again with every message enabled:

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java \
  -Dexec.mainClass=fr.emse.environment.Main -DLOG_LEVEL=TRACE
```

Then open `logs/monitor.log` and look for the DEBUG and TRACE lines. The `logs/` folder is
ignored by Git.

## 6. Run the tests

```bash
mvn test
```

| Test class | What it checks |
|---|---|
| `SensorTest` | validation, boundary values (-50, 100, 0), blank IDs, `NaN`, state kept after a rejected update |
| `SensorManagerTest` | thresholds, one warning per abnormal measurement, INFO result, null handling |
| `MainTest` | the demo runs end to end |

Run a single class:

```bash
mvn test -Dtest=SensorManagerTest
```

`SensorManagerTest` checks the behavior through the log events, captured by a Logback
`ListAppender`.

### Exercise: add a test

Open `SensorTest.java` and add:

```java
@Test
void shouldStoreNewTemperature() {
    final Sensor sensor = new Sensor("S1", 20.0, 50.0);

    sensor.setTemperature(25.5);

    assertEquals(25.5, sensor.getTemperature(), DELTA);
}
```

Run `mvn test`: the count of tests goes up by one. Now break the code on purpose (for example
change `-50.0` to `-40.0` in `Sensor.MIN_TEMPERATURE`) and run `mvn test` again: the boundary
test fails and tells you which value was wrongly accepted or rejected. Undo the change.

## 7. Static analysis and pre-commit

Static analysis uses Checkstyle, configured in `config/checkstyle/checkstyle.xml`:

```bash
mvn checkstyle:check
```

### Exercise: trigger a violation

In `Main.java`, replace one `LOGGER.info(...)` call with `System.out.println("hello");` and run:

```bash
mvn checkstyle:check
```

The build fails with a message such as
`Use SLF4J logger instead of System.out / System.err`. Undo the change.

### Run the checks automatically on every commit

```bash
pre-commit install
pre-commit run --all-files
```

From now on, `git commit` runs Checkstyle and the unit tests first, and the commit is
refused if either fails.

## 8. Generate the API documentation

```bash
mvn javadoc:javadoc
```

Open the generated `index.html` (by default under `target/reports/apidocs/`) in a browser:

```bash
xdg-open target/reports/apidocs/index.html
```

On macOS use `open`, on Windows `start`.

## 9. Extend the application: add a low-temperature rule

1. In `SensorManager`, add a constant:

   ```java
   private static final double MIN_NORMAL_TEMPERATURE = 5.0;
   ```

2. In `analyzeSensor`, after the high-temperature check, add:

   ```java
   if (temperature < MIN_NORMAL_TEMPERATURE) {
       abnormal = true;
       LOGGER.warn("Low temperature detected on sensor {}: {} C (threshold {} C)",
               id, temperature, MIN_NORMAL_TEMPERATURE);
   }
   ```

3. In `SensorManagerTest`, add a test following the pattern of `shouldWarnOnHighTemperatureOnly`:

   ```java
   @Test
   void shouldWarnOnLowTemperature() {
       manager.analyzeSensor(new Sensor("S7", 2.0, 50.0));

       final List<String> warnings = messagesAt(Level.WARN);
       assertEquals(1, warnings.size());
       assertTrue(warnings.get(0).contains("Low temperature"));
   }
   ```

4. Add a sensor with a low temperature to `Main` and run the application. Finish with
   `mvn clean verify` to check that the analysis, the tests and the build all pass.

## 10. Troubleshooting

| Problem | Likely cause and fix |
|---|---|
| `mvn: command not found` | Maven is not installed or not on the `PATH` |
| `release version 21 not supported` | JDK older than 21: install JDK 21 and check `java -version` |
| Build fails in `checkstyle` | Read the file and line in the message and fix the rule violation |
| Dependencies cannot be downloaded | Check your internet connection or proxy settings |
| Commit refused by pre-commit | A hook failed: read its output, fix the problem and commit again |

## 11. Next steps

- Read the [README](../../README.md) for the full reference of the project.
- Add a new measurement type (for example CO2) to `Sensor` and `SensorManager`.
- Read the sensor values from a CSV file instead of hard-coding them in `Main`.
