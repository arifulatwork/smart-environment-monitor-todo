package fr.emse.environment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SensorTest {

    @Test
    void shouldCreateSensorWithValidValues() {
        final Sensor sensor = new Sensor("SENSOR_001", 24.5, 55.0);

        assertEquals("SENSOR_001", sensor.getSensorId());
        assertEquals(24.5, sensor.getTemperature());
        assertEquals(55.0, sensor.getHumidity());
    }

    @Test
    void shouldRejectTemperatureBelowMinimum() {
        final Sensor sensor = new Sensor("SENSOR_001", 20.0, 50.0);

        assertThrows(IllegalArgumentException.class,
                () -> sensor.setTemperature(-51.0));
    }

    @Test
    void shouldRejectTemperatureAboveMaximum() {
        final Sensor sensor = new Sensor("SENSOR_001", 20.0, 50.0);

        assertThrows(IllegalArgumentException.class,
                () -> sensor.setTemperature(101.0));
    }

    @Test
    void shouldRejectHumidityBelowMinimum() {
        final Sensor sensor = new Sensor("SENSOR_001", 20.0, 50.0);

        assertThrows(IllegalArgumentException.class,
                () -> sensor.setHumidity(-1.0));
    }

    @Test
    void shouldRejectHumidityAboveMaximum() {
        final Sensor sensor = new Sensor("SENSOR_001", 20.0, 50.0);

        assertThrows(IllegalArgumentException.class,
                () -> sensor.setHumidity(101.0));
    }
}
