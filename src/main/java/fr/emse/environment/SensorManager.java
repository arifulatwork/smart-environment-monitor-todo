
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
    public void analyzeSensor(Sensor sensor) {

        LOGGER.trace("Starting sensor analysis");

        if (sensor == null) {
            LOGGER.error("Cannot analyze a null sensor");
            throw new IllegalArgumentException("Sensor cannot be null");
        }

        final double temperature = sensor.getTemperature();
        final double humidity = sensor.getHumidity();

        LOGGER.debug("Sensor {} temperature: {}",
                sensor.getSensorId(), temperature);

        LOGGER.debug("Sensor {} humidity: {}",
                sensor.getSensorId(), humidity);

        LOGGER.info("Processing sensor: {}", sensor.getSensorId());

        if (temperature > MAX_NORMAL_TEMPERATURE) {
            LOGGER.warn("High temperature detected on sensor {}: {} °C",
                    sensor.getSensorId(), temperature);
        }

        if (humidity > MAX_NORMAL_HUMIDITY) {
            LOGGER.warn("High humidity detected on sensor {}: {}%",
                    sensor.getSensorId(), humidity);
        }

        LOGGER.info("Analysis completed for sensor {}",
                sensor.getSensorId());
    }
}
