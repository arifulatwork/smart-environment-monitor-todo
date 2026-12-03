
package fr.emse.environment;

/**
 * Represents an environmental sensor.
 * Stores temperature and humidity measurements.
 */
public class Sensor {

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
            throw new IllegalArgumentException("Sensor ID cannot be empty");
        }

        this.sensorId = sensorId;
        setTemperature(temperature);
        setHumidity(humidity);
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
        if (temperature < -50 || temperature > 100) {
            throw new IllegalArgumentException("Invalid temperature");
        }
        this.temperature = temperature;
    }

    /**
     * Updates the humidity measurement.
     *
     * @param humidity new relative humidity percentage
     * @throws IllegalArgumentException if humidity is outside 0 to 100
     */
    public void setHumidity(double humidity) {
        if (humidity < 0 || humidity > 100) {
            throw new IllegalArgumentException("Invalid humidity");
        }
        this.humidity = humidity;
    }
}
