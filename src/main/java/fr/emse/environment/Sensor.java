
package fr.emse.environment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Represents an environmental sensor.
 * Stores temperature and humidity measurements.
 */
public class Sensor {

    private static final Logger LOGGER = LoggerFactory.getLogger(Sensor.class);

    private static final double MIN_TEMPERATURE = -50.0;
    private static final double MAX_TEMPERATURE = 100.0;
    private static final double MIN_HUMIDITY = 0.0;
    private static final double MAX_HUMIDITY = 100.0;

    private final String sensorId;
    private double temperature;
    private double humidity;

    /**
     * Creates a sensor with its initial measurements.
     *
     * @param sensorId unique identifier of the sensor
     * @param temperature initial temperature in Celsius
     * @param humidity initial relative humidity percentage
     * @throws IllegalArgumentException if the ID or measurements are invalid
     */
    public Sensor(String sensorId, double temperature, double humidity) {
        if (sensorId == null || sensorId.isBlank()) {
            LOGGER.warn("Sensor creation rejected: sensor ID is null or blank");
            throw new IllegalArgumentException("Sensor ID cannot be empty");
        }

        this.sensorId = sensorId;
        setTemperature(temperature);
        setHumidity(humidity);
        LOGGER.debug("Sensor {} created (temperature={} C, humidity={}%)",
                sensorId, temperature, humidity);
    }

    /**
     * Returns the sensor identifier.
     *
     * @return unique sensor identifier
     */
    public String getSensorId() {
        return sensorId;
    }

    /**
     * Returns the current temperature measurement.
     *
     * @return temperature in Celsius
     */
    public double getTemperature() {
        return temperature;
    }

    /**
     * Returns the current humidity measurement.
     *
     * @return relative humidity percentage
     */
    public double getHumidity() {
        return humidity;
    }

    /**
     * Updates the temperature measurement.
     *
     * @param temperature new temperature in Celsius
     * @throws IllegalArgumentException if temperature is outside -50 to 100
     */
    public void setTemperature(double temperature) {
        if (Double.isNaN(temperature)
                || temperature < MIN_TEMPERATURE || temperature > MAX_TEMPERATURE) {
            LOGGER.warn("Sensor {}: temperature {} C rejected (valid range {} to {})",
                    sensorId, temperature, MIN_TEMPERATURE, MAX_TEMPERATURE);
            throw new IllegalArgumentException("Invalid temperature: " + temperature);
        }
        LOGGER.trace("Sensor {}: temperature updated to {} C", sensorId, temperature);
        this.temperature = temperature;
    }

    /**
     * Updates the humidity measurement.
     *
     * @param humidity new relative humidity percentage
     * @throws IllegalArgumentException if humidity is outside 0 to 100
     */
    public void setHumidity(double humidity) {
        if (Double.isNaN(humidity)
                || humidity < MIN_HUMIDITY || humidity > MAX_HUMIDITY) {
            LOGGER.warn("Sensor {}: humidity {}% rejected (valid range {} to {})",
                    sensorId, humidity, MIN_HUMIDITY, MAX_HUMIDITY);
            throw new IllegalArgumentException("Invalid humidity: " + humidity);
        }
        LOGGER.trace("Sensor {}: humidity updated to {}%", sensorId, humidity);
        this.humidity = humidity;
    }
}
