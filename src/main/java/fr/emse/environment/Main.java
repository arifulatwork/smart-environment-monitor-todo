package fr.emse.environment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point of the Smart Environment Monitor application.
 * Initializes sensors and starts environmental monitoring.
 */
public final class Main {

    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    private Main() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Starts the environmental monitoring application.
     *
     * @param args command-line arguments
     */
    public static void main(final String[] args) {

        final SensorManager manager = new SensorManager();

        final Sensor sensor1 = new Sensor("SENSOR_01", 24.5, 55.0);
        final Sensor sensor2 = new Sensor("SENSOR_02", 33.2, 78.0);
        final Sensor sensor3 = new Sensor("SENSOR_03", 27.0, 62.0);

        LOGGER.info("=== SMART ENVIRONMENT MONITOR ===");

        manager.analyzeSensor(sensor1);
        manager.analyzeSensor(sensor2);
        manager.analyzeSensor(sensor3);

        try {
            final Sensor faulty = new Sensor("SENSOR_04", 150.0, 50.0);
            manager.analyzeSensor(faulty);
        } catch (IllegalArgumentException e) {
            LOGGER.error("Skipping SENSOR_04: invalid measurement ({})", e.getMessage(), e);
        }

        LOGGER.info("=== MONITORING COMPLETED ===");
    }
}
