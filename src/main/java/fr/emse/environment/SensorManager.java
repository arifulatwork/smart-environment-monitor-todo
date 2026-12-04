
package fr.emse.environment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Manages environmental sensors and analyzes measurements.
 * Detects abnormal temperature and humidity conditions.
 */
public class SensorManager {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(SensorManager.class);

    private static final double MAX_NORMAL_TEMPERATURE = 30.0;
    private static final double MAX_NORMAL_HUMIDITY = 70.0;

    /**
     * Creates a sensor manager.
     */
    public SensorManager() {
        // Default sensor manager constructor.
    }

    /**
     * Analyzes the readings from a sensor.
     * Logs temperature and humidity values and reports abnormal conditions.
     *
     * @param sensor environmental sensor to analyze
     * @throws IllegalArgumentException if the sensor is null
     */
    public void analyzeSensor(final Sensor sensor) {

        if (sensor == null) {
            LOGGER.error("Cannot analyze a null sensor");
            throw new IllegalArgumentException("Sensor cannot be null");
        }

        final String id = sensor.getSensorId();
        final double temperature = sensor.getTemperature();
        final double humidity = sensor.getHumidity();

        LOGGER.trace("Starting analysis of sensor {}", id);
        LOGGER.debug("Sensor {} readings: temperature={} C, humidity={}%",
                id, temperature, humidity);

        boolean abnormal = false;

        if (temperature > MAX_NORMAL_TEMPERATURE) {
            abnormal = true;
            LOGGER.warn("High temperature detected on sensor {}: {} C (threshold {} C)",
                    id, temperature, MAX_NORMAL_TEMPERATURE);
        }

        if (humidity > MAX_NORMAL_HUMIDITY) {
            abnormal = true;
            LOGGER.warn("High humidity detected on sensor {}: {}% (threshold {}%)",
                    id, humidity, MAX_NORMAL_HUMIDITY);
        }

        if (abnormal) {
            LOGGER.info("Analysis completed for sensor {}: abnormal conditions found", id);
        } else {
            LOGGER.info("Analysis completed for sensor {}: all readings normal", id);
        }
    }
}
