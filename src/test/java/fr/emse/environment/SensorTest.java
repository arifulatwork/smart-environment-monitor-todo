package fr.emse.environment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class SensorTest {

    private static final double DELTA = 0.0001;

    // ---------- construction ----------

    @Test
    void shouldCreateSensorWithValidValues() {
        final Sensor sensor = new Sensor("SENSOR_001", 24.5, 55.0);

        assertEquals("SENSOR_001", sensor.getSensorId());
        assertEquals(24.5, sensor.getTemperature(), DELTA);
        assertEquals(55.0, sensor.getHumidity(), DELTA);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "   "})
    void shouldRejectNullOrBlankSensorId(final String id) {
        assertThrows(IllegalArgumentException.class,
                () -> new Sensor(id, 20.0, 50.0));
    }

    @Test
    void shouldRejectInvalidTemperatureAtConstruction() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sensor("S1", 150.0, 50.0));
    }

    @Test
    void shouldRejectInvalidHumidityAtConstruction() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sensor("S1", 20.0, 120.0));
    }

    // ---------- boundary values ----------

    @ParameterizedTest
    @ValueSource(doubles = {-50.0, -0.5, 0.0, 99.9, 100.0})
    void shouldAcceptTemperatureInsideOrOnLimits(final double value) {
        final Sensor sensor = new Sensor("S1", 20.0, 50.0);

        sensor.setTemperature(value);

        assertEquals(value, sensor.getTemperature(), DELTA);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-50.1, -51.0, 100.1, 101.0,
        Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void shouldRejectTemperatureOutsideLimits(final double value) {
        final Sensor sensor = new Sensor("S1", 20.0, 50.0);

        assertThrows(IllegalArgumentException.class,
                () -> sensor.setTemperature(value));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.1, 50.0, 99.9, 100.0})
    void shouldAcceptHumidityInsideOrOnLimits(final double value) {
        final Sensor sensor = new Sensor("S1", 20.0, 50.0);

        sensor.setHumidity(value);

        assertEquals(value, sensor.getHumidity(), DELTA);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.1, -1.0, 100.1, 101.0,
        Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void shouldRejectHumidityOutsideLimits(final double value) {
        final Sensor sensor = new Sensor("S1", 20.0, 50.0);

        assertThrows(IllegalArgumentException.class,
                () -> sensor.setHumidity(value));
    }

    // ---------- state consistency ----------

    @Test
    void shouldKeepPreviousTemperatureWhenNewValueIsRejected() {
        final Sensor sensor = new Sensor("S1", 21.0, 50.0);

        assertThrows(IllegalArgumentException.class,
                () -> sensor.setTemperature(500.0));

        assertEquals(21.0, sensor.getTemperature(), DELTA);
    }

    @Test
    void shouldKeepPreviousHumidityWhenNewValueIsRejected() {
        final Sensor sensor = new Sensor("S1", 21.0, 45.0);

        assertThrows(IllegalArgumentException.class,
                () -> sensor.setHumidity(-10.0));

        assertEquals(45.0, sensor.getHumidity(), DELTA);
    }

    @Test
    void shouldIncludeRejectedValueInExceptionMessage() {
        final Sensor sensor = new Sensor("S1", 21.0, 45.0);

        final IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> sensor.setTemperature(150.0));

        assertTrue(error.getMessage().contains("150.0"));
    }
}
