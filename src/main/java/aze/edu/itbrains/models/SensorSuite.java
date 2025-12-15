package aze.edu.itbrains.models;

public class SensorSuite {
    private boolean cameraOk;
    private boolean radarOk;
    private boolean lidarOk;
    private boolean gpsOk;
    private boolean laneAssistOk;

    public SensorSuite(boolean cameraOk, boolean radarOk, boolean lidarOk, boolean gpsOk, boolean laneAssistOk) {
        this.cameraOk = cameraOk;
        this.radarOk = radarOk;
        this.lidarOk = lidarOk;
        this.gpsOk = gpsOk;
        this.laneAssistOk = laneAssistOk;
    }

    public boolean allOk() {
        return cameraOk && radarOk && lidarOk && gpsOk && laneAssistOk;
    }

    public boolean isCameraOk() { return cameraOk; }
    public void setCameraOk(boolean cameraOk) { this.cameraOk = cameraOk; }

    public boolean isRadarOk() { return radarOk; }
    public void setRadarOk(boolean radarOk) { this.radarOk = radarOk; }

    public boolean isLidarOk() { return lidarOk; }
    public void setLidarOk(boolean lidarOk) { this.lidarOk = lidarOk; }

    public boolean isGpsOk() { return gpsOk; }
    public void setGpsOk(boolean gpsOk) { this.gpsOk = gpsOk; }

    public boolean isLaneAssistOk() { return laneAssistOk; }
    public void setLaneAssistOk(boolean laneAssistOk) { this.laneAssistOk = laneAssistOk; }

    @Override
    public String toString() {
        return String.format("Sensors [camera=%b, radar=%b, lidar=%b, gps=%b, laneAssist=%b]",
                cameraOk, radarOk, lidarOk, gpsOk, laneAssistOk);
    }
}
