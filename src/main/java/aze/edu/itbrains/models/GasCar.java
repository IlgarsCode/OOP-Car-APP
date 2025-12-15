package aze.edu.itbrains.models;

import aze.edu.itbrains.exceptions.IllegalOperationException;
import aze.edu.itbrains.exceptions.InsufficientEnergyException;
import aze.edu.itbrains.interfaces.Car;
import aze.edu.itbrains.interfaces.Refuelable;

public class GasCar extends Car implements Refuelable {

    private double fuelLiters;
    private double tankCapacityLiters;
    private double fuelConsumptionPer100Km;

    public GasCar(String brand, String model, int year,
                  SensorSuite sensors, double tankCapacityLiters,
                  double fuelConsumptionPer100Km) {
        super(brand, model, year, sensors);
        this.tankCapacityLiters = tankCapacityLiters;
        this.fuelConsumptionPer100Km = fuelConsumptionPer100Km;
        this.fuelLiters = tankCapacityLiters * 0.5;
    }

    @Override
    public void drive(double km) {
        if (!isRunning()) throw new IllegalOperationException("Maşın işlək deyil!");
        if (!hasEnoughEnergyFor(km)) throw new InsufficientEnergyException("Yanacaq çatmır!");

        double effectiveKm = km;
        if (isAutopilotOn()) {
            effectiveKm *= 0.95;
        }

        consumeFor(effectiveKm);
        addDistance(km);
        System.out.printf("%s %.1f km getdi. Qalan yanacaq: %.2f L\n", getBrand(), km, fuelLiters);
    }

    @Override
    public void refuel(double liters) {
        if (liters <= 0) throw new IllegalOperationException("Yanlış yanacaq miqdarı!");
        if (fuelLiters + liters > tankCapacityLiters) {
            fuelLiters = tankCapacityLiters;
            System.out.println("Depo tam doldu.");
        } else {
            fuelLiters += liters;
            System.out.printf("%.1f L yanacaq əlavə edildi. Hazırda: %.2f L\n", liters, fuelLiters);
        }
    }

    @Override
    protected boolean hasEnoughEnergyFor(double km) {
        double needed = (km / 100.0) * fuelConsumptionPer100Km;
        return fuelLiters >= needed;
    }

    @Override
    protected void consumeFor(double km) {
        double used = (km / 100.0) * fuelConsumptionPer100Km;
        fuelLiters -= used;
    }

    public double getFuelLiters() { return fuelLiters; }

    @Override
    public void enableAutopilot() {
        if (fuelLiters < 5) {
            System.out.println("Yanacaq azdır (min 5L) — autopilot aktiv edilə bilməz!");
            return;
        }
        super.enableAutopilot();
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Yanacaq: %.2f/%.1f L", fuelLiters, tankCapacityLiters);
    }
}
