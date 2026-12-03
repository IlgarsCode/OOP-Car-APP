package aze.edu.itbrains.models;

/**
 * Immutable snapshot of the car's driver-assistance sensors.
 * To change a reading, create a new instance and pass it to {@link Car#updateSensors(SensorSuite)},
 * so the car can re-check its autopilot.
 */
public record SensorSuite(boolean cameraOk, boolean radarOk, boolean lidarOk,
                          boolean gpsOk, boolean laneAssistOk) {

    public static SensorSuite allWorking() {
        return new SensorSuite(true, true, true, true, true);
    }

    public boolean allOk() {
        return cameraOk && radarOk && lidarOk && gpsOk && laneAssistOk;
    }

    @Override
    public String toString() {
        return String.format("Sensors [camera=%b, radar=%b, lidar=%b, gps=%b, laneAssist=%b]",
                cameraOk, radarOk, lidarOk, gpsOk, laneAssistOk);
    }
}
