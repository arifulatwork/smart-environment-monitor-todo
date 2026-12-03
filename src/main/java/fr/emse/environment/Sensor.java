
package fr.emse.environment;

/**
 * Represents an environmental sensor.
 * Stores temperature and humidity measurements.
 */
public class Sensor {

    private final String sensorId;
    private double temperature;
    private double humidity;

    public Sensor(String sensorId, double temperature, double humidity) {
        if (sensorId == null || sensorId.isBlank()) {
            throw new IllegalArgumentException("Sensor ID cannot be empty");
        }

        this.sensorId = sensorId;
        setTemperature(temperature);
        setHumidity(humidity);
    }

    public String getSensorId() {
        return sensorId;
    }

    public double getTemperature() {
        return temperature;
    }

    public double getHumidity() {
        return humidity;
    }

    public void setTemperature(double temperature) {
        if (temperature < -50 || temperature > 100) {
            throw new IllegalArgumentException("Invalid temperature");
        }
        this.temperature = temperature;
    }

    public void setHumidity(double humidity) {
        if (humidity < 0 || humidity > 100) {
            throw new IllegalArgumentException("Invalid humidity");
        }
        this.humidity = humidity;
    }
}
