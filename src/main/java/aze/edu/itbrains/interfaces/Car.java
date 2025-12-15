package aze.edu.itbrains.interfaces;

import aze.edu.itbrains.models.SensorSuite;

public abstract class Car implements Drivable, AutoPilotCapable {

    private String brand;
    private String model;
    private int year;
    private double odometerKm;
    private boolean isRunning;
    private boolean autopilotOn;
    private SensorSuite sensors;

    protected Car(String brand, String model, int year, SensorSuite sensors) {
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.sensors = sensors;
        this.odometerKm = 0;
        this.isRunning = false;
        this.autopilotOn = false;
    }

    @Override
    public void start() {
        if (isRunning) {
            System.out.println(brand + " artıq işdədir");
        } else {
            isRunning = true;
            System.out.println(brand + " işə salındı");
        }
    }

    @Override
    public void stop() {
        if (!isRunning) {
            System.out.println(brand + " artıq dayanıb");
        } else {
            isRunning = false;
            autopilotOn = false;
            System.out.println(brand + " dayandı");
        }
    }

    @Override
    public void enableAutopilot() {
        if (!isRunning) {
            System.out.println("Avtopilot yalnız avtomobil işlək olanda aktivləşə bilər");
            return;
        }
        if (!getSensors().allOk()) {
            System.out.println("Sensor xətası: avtopilot aktivləşə bilməz");
            return;
        }
        autopilotOn = true;
        System.out.println("Avtopilot aktivləşdirildi");
    }

    @Override
    public void disableAutopilot() {
        if (autopilotOn) {
            autopilotOn = false;
            System.out.println("Avtopilot söndürüldü");
        } else {
            System.out.println("Avtopilot onsuz da bağlıdır");
        }
    }

    protected void addDistance(double km) {
        this.odometerKm += km;
    }

    public boolean isRunning() { return isRunning; }
    public boolean isAutopilotOn() { return autopilotOn; }
    public double getOdometerKm() { return odometerKm; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }

    protected abstract boolean hasEnoughEnergyFor(double km);
    protected abstract void consumeFor(double km);

    @Override
    public String toString() {
        return String.format("%s %s (%d) | Yürüş: %.1f km | Avtopilot: %s",
                brand, model, year, odometerKm, autopilotOn ? "Aciq" : "Bağlı");
    }

    public SensorSuite getSensors() {
        return sensors;
    }
}
