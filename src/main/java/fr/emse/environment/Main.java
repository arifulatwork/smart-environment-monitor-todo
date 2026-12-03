
package fr.emse.environment;

/**
 * Entry point of the Smart Environment Monitor application.
 * Initializes sensors and starts environmental monitoring.
 */
public class Main {

    /**
     * Creates the main application instance.
     */
    public Main() {
        // Default application constructor.
    }

    /**
     * Starts the environmental monitoring application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        final SensorManager manager = new SensorManager();

        final Sensor sensor1 = new Sensor("SENSOR_01", 24.5, 55.0);
        final Sensor sensor2 = new Sensor("SENSOR_02", 33.2, 78.0);
        final Sensor sensor3 = new Sensor("SENSOR_03", 27.0, 62.0);

        System.out.println("=== SMART ENVIRONMENT MONITOR ===");

        manager.analyzeSensor(sensor1);
        manager.analyzeSensor(sensor2);
        manager.analyzeSensor(sensor3);

        System.out.println("=== MONITORING COMPLETED ===");
    }
}
