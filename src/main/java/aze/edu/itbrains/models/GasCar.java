package aze.edu.itbrains.models;

import aze.edu.itbrains.interfaces.Refuelable;

import java.util.Optional;

/** A car that runs on fuel, measured in litres. */
public class GasCar extends Car implements Refuelable {

    /** A new car starts with a half-full tank. */
    public static final double INITIAL_FILL_RATIO = 0.5;

    /** Autopilot needs at least this much fuel. */
    public static final double MIN_FUEL_FOR_AUTOPILOT_LITERS = 5;

    private final double tankCapacityLiters;
    private final double fuelConsumptionPer100Km;
    private double fuelLiters;

    public GasCar(String brand, String model, int year,
                  SensorSuite sensors, double tankCapacityLiters,
                  double fuelConsumptionPer100Km) {
        super(brand, model, year, sensors);
        this.tankCapacityLiters = requirePositive(tankCapacityLiters, "Depo tutumu müsbət olmalıdır!");
        this.fuelConsumptionPer100Km = requirePositive(fuelConsumptionPer100Km,
                "Yanacaq sərfiyyatı müsbət olmalıdır!");
        this.fuelLiters = tankCapacityLiters * INITIAL_FILL_RATIO;
    }

    /**
     * Adds fuel up to the tank capacity.
     *
     * @return the litres actually added (less than requested when the tank becomes full)
     */
    @Override
    public double refuel(double liters) {
        requirePositive(liters, "Yanlış yanacaq miqdarı!");
        double added = Math.min(liters, tankCapacityLiters - fuelLiters);
        fuelLiters += added;
        return added;
    }

    @Override
    protected double energyNeededFor(double km) {
        return (km / 100.0) * fuelConsumptionPer100Km;
    }

    @Override
    protected void consumeEnergy(double amount) {
        fuelLiters -= amount;
    }

    @Override
    protected Optional<String> autopilotBlockReason() {
        Optional<String> baseReason = super.autopilotBlockReason();
        if (baseReason.isPresent()) {
            return baseReason;
        }
        if (fuelLiters < MIN_FUEL_FOR_AUTOPILOT_LITERS) {
            return Optional.of("Yanacaq azdır (min " + (int) MIN_FUEL_FOR_AUTOPILOT_LITERS
                    + " L) — avtopilotu aktivləşdirmək mümkün deyil!");
        }
        return Optional.empty();
    }

    public double getFuelLiters() {
        return fuelLiters;
    }

    public double getTankCapacityLiters() {
        return tankCapacityLiters;
    }

    public double getFuelConsumptionPer100Km() {
        return fuelConsumptionPer100Km;
    }

    @Override
    public double getEnergyLevel() {
        return fuelLiters;
    }

    @Override
    public double getEnergyCapacity() {
        return tankCapacityLiters;
    }

    @Override
    public String getEnergyUnit() {
        return "L";
    }

    @Override
    public String getEnergyLabel() {
        return "Yanacaq";
    }
}
