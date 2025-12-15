package aze.edu.itbrains.models;

import aze.edu.itbrains.exceptions.IllegalOperationException;
import aze.edu.itbrains.exceptions.InsufficientEnergyException;
import aze.edu.itbrains.interfaces.Car;
import aze.edu.itbrains.interfaces.Rechargeable;

public class ElectricCar extends Car implements Rechargeable {
    private double batteryKWh;
    private double batteryCapacityKWh;
    private double consumptionKWhPer100Km;
    private int regenPercent; // 0–10%

    public ElectricCar(String brand, String model, int year,
                       SensorSuite sensors, double batteryCapacityKWh,
                       double consumptionKWhPer100Km, int regenPercent) {
        super(brand, model, year, sensors);
        this.batteryCapacityKWh = batteryCapacityKWh;
        this.consumptionKWhPer100Km = consumptionKWhPer100Km;
        this.regenPercent = regenPercent;
        this.batteryKWh = batteryCapacityKWh * 0.6;
    }
    @Override
    public void drive(double km) {
        if (!isRunning()) throw new IllegalOperationException("Maşın işlək deyil!");
        if (!hasEnoughEnergyFor(km)) throw new InsufficientEnergyException("Batareya çatmır!");

        double effectiveKm = km;
        if (isAutopilotOn()) {
            effectiveKm *= 0.95;
        }
        consumeFor(effectiveKm);
        addDistance(km);
        double regen = (km / 100.0) * consumptionKWhPer100Km * (regenPercent / 100.0);
        batteryKWh = Math.min(batteryCapacityKWh, batteryKWh + regen);

        System.out.printf("%s %.1f km getdi. Qalan enerji: %.2f kWh\n", getBrand(), km, batteryKWh);
    }
    @Override
    public void recharge(double kWh) {
        if (kWh <= 0) throw new IllegalOperationException("Yanlış enerji miqdarı!");
        if (batteryKWh + kWh > batteryCapacityKWh) {
            batteryKWh = batteryCapacityKWh;
            System.out.println("Batareya tam doldu.");
        } else {
            batteryKWh += kWh;
            System.out.printf("%.1f kWh enerji əlavə edildi. Hazırda: %.2f kWh\n", kWh, batteryKWh);
        }
    }

    @Override
    protected boolean hasEnoughEnergyFor(double km) {
        double needed = (km / 100.0) * consumptionKWhPer100Km;
        return batteryKWh >= needed;
    }

    @Override
    protected void consumeFor(double km) {
        double used = (km / 100.0) * consumptionKWhPer100Km;
        batteryKWh -= used;
    }

    @Override
    public void enableAutopilot() {
        double minEnergy = batteryCapacityKWh * 0.15;
        if (batteryKWh < minEnergy) {
            System.out.println("Enerji azdır (min 15%) — autopilot aktiv edilməsi münkün deyil!");
            return;
        }
        super.enableAutopilot();
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Batareya: %.2f/%.1f kWh", batteryKWh, batteryCapacityKWh);
    }
}

