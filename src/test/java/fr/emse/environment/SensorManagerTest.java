package fr.emse.environment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

/**
 * Tests the analysis rules of {@link SensorManager}.
 * The rules are observable through the log events, which are captured
 * with an in-memory Logback appender.
 */
class SensorManagerTest {

    private final SensorManager manager = new SensorManager();

    private Logger managerLogger;
    private Level previousLevel;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void attachAppender() {
        managerLogger = (Logger) LoggerFactory.getLogger(SensorManager.class);
        previousLevel = managerLogger.getLevel();
        managerLogger.setLevel(Level.TRACE);

        appender = new ListAppender<>();
        appender.start();
        managerLogger.addAppender(appender);
    }

    @AfterEach
    void detachAppender() {
        managerLogger.detachAppender(appender);
        appender.stop();
        managerLogger.setLevel(previousLevel);
    }

    private List<String> messagesAt(final Level level) {
        return appender.list.stream()
                .filter(event -> event.getLevel() == level)
                .map(ILoggingEvent::getFormattedMessage)
                .toList();
    }

    // ---------- normal conditions ----------

    @Test
    void shouldNotWarnWhenReadingsAreNormal() {
        manager.analyzeSensor(new Sensor("S1", 25.0, 50.0));

        assertTrue(messagesAt(Level.WARN).isEmpty());
        assertTrue(messagesAt(Level.ERROR).isEmpty());
    }

    @Test
    void shouldReportNormalResultAtInfoLevel() {
        manager.analyzeSensor(new Sensor("S1", 25.0, 50.0));

        final List<String> info = messagesAt(Level.INFO);
        assertEquals(1, info.size());
        assertTrue(info.get(0).contains("S1"));
        assertTrue(info.get(0).contains("all readings normal"));
    }

    @Test
    void shouldNotWarnExactlyOnThresholds() {
        manager.analyzeSensor(new Sensor("S1", 30.0, 70.0));

        assertTrue(messagesAt(Level.WARN).isEmpty());
    }

    // ---------- abnormal conditions ----------

    @Test
    void shouldWarnOnHighTemperatureOnly() {
        manager.analyzeSensor(new Sensor("S2", 30.1, 50.0));

        final List<String> warnings = messagesAt(Level.WARN);
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("High temperature"));
        assertTrue(warnings.get(0).contains("S2"));
        assertTrue(warnings.get(0).contains("30.1"));
    }

    @Test
    void shouldWarnOnHighHumidityOnly() {
        manager.analyzeSensor(new Sensor("S3", 20.0, 70.1));

        final List<String> warnings = messagesAt(Level.WARN);
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("High humidity"));
        assertTrue(warnings.get(0).contains("S3"));
        assertTrue(warnings.get(0).contains("70.1"));
    }

    @Test
    void shouldWarnTwiceWhenBothTemperatureAndHumidityAreHigh() {
        manager.analyzeSensor(new Sensor("S4", 40.0, 90.0));

        assertEquals(2, messagesAt(Level.WARN).size());
    }

    @Test
    void shouldReportAbnormalResultAtInfoLevel() {
        manager.analyzeSensor(new Sensor("S4", 40.0, 50.0));

        final List<String> info = messagesAt(Level.INFO);
        assertEquals(1, info.size());
        assertTrue(info.get(0).contains("abnormal conditions found"));
    }

    // ---------- error handling ----------

    @Test
    void shouldRejectNullSensor() {
        final IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> manager.analyzeSensor(null));

        assertEquals("Sensor cannot be null", error.getMessage());
    }

    @Test
    void shouldLogErrorWhenSensorIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.analyzeSensor(null));

        final List<String> errors = messagesAt(Level.ERROR);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("null sensor"));
    }

    // ---------- other log levels ----------

    @Test
    void shouldLogReadingsAtDebugLevel() {
        manager.analyzeSensor(new Sensor("S5", 22.5, 48.0));

        final List<String> debug = messagesAt(Level.DEBUG);
        assertEquals(1, debug.size());
        assertTrue(debug.get(0).contains("S5"));
        assertTrue(debug.get(0).contains("22.5"));
        assertTrue(debug.get(0).contains("48.0"));
    }

    @Test
    void shouldLogStartOfAnalysisAtTraceLevel() {
        manager.analyzeSensor(new Sensor("S6", 22.0, 48.0));

        assertEquals(1, messagesAt(Level.TRACE).size());
    }

    @Test
    void shouldAnalyzeSeveralSensorsIndependently() {
        assertDoesNotThrow(() -> {
            manager.analyzeSensor(new Sensor("A", 20.0, 40.0));
            manager.analyzeSensor(new Sensor("B", 35.0, 80.0));
        });

        assertEquals(2, messagesAt(Level.WARN).size());
        assertEquals(2, messagesAt(Level.INFO).size());
    }
}
