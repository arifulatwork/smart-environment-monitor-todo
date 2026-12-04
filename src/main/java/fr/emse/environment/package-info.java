/**
 * Smart Environment Monitor: reads temperature and humidity measurements
 * from environmental sensors, validates them and reports abnormal conditions
 * through SLF4J logging.
 *
 * <p>Main classes:</p>
 * <ul>
 *   <li>{@link fr.emse.environment.Sensor}: a sensor holding validated measurements;</li>
 *   <li>{@link fr.emse.environment.SensorManager}: analyzes sensor readings against
 *       thresholds;</li>
 *   <li>{@link fr.emse.environment.Main}: demo entry point.</li>
 * </ul>
 */
package fr.emse.environment;
