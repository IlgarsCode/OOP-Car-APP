package aze.edu.itbrains.models;

import aze.edu.itbrains.interfaces.Rechargeable;

import java.util.Optional;

/** A battery-powered car with regenerative braking, energy measured in kWh. */
public class ElectricCar extends Car implements Rechargeable {

    /** A new car starts with a 60% charged battery. */
    public static final double INITIAL_CHARGE_RATIO = 0.6;

    /** Autopilot needs at least 15% of the battery capacity. */
    public static final double MIN_CHARGE_RATIO_FOR_AUTOPILOT = 0.15;

    /** Allowed range for the regeneration percentage. */
    public static final int MAX_REGEN_PERCENT = 10;

    private final double batteryCapacityKWh;
    private final double consumptionKWhPer100Km;
    private final int regenPercent;
    private double batteryKWh;

    public ElectricCar(String brand, String model, int year,
                       SensorSuite sensors, double batteryCapacityKWh,
                       double consumptionKWhPer100Km, int regenPercent) {
        super(brand, model, year, sensors);
        this.batteryCapacityKWh = requirePositive(batteryCapacityKWh, "Batareya tutumu müsbət olmalıdır!");
        this.consumptionKWhPer100Km = requirePositive(consumptionKWhPer100Km,
                "Enerji sərfiyyatı müsbət olmalıdır!");
        if (regenPercent < 0 || regenPercent > MAX_REGEN_PERCENT) {
            throw new IllegalArgumentException("Rekuperasiya faizi 0 ilə " + MAX_REGEN_PERCENT + " arasında olmalıdır!");
        }
        this.regenPercent = regenPercent;
        this.batteryKWh = batteryCapacityKWh * INITIAL_CHARGE_RATIO;
    }

    /**
     * Adds energy up to the battery capacity.
     *
     * @return the kWh actually added (less than requested when the battery becomes full)
     */
    @Override
    public double recharge(double kWh) {
        requirePositive(kWh, "Yanlış enerji miqdarı!");
        double added = Math.min(kWh, batteryCapacityKWh - batteryKWh);
        batteryKWh += added;
        return added;
    }

    @Override
    protected double energyNeededFor(double km) {
        return (km / 100.0) * consumptionKWhPer100Km;
    }

    @Override
    protected void consumeEnergy(double amount) {
        batteryKWh -= amount;
    }

    /** Regenerative braking returns {@code regenPercent}% of the energy the trip used. */
    @Override
    protected void afterDrive(double energyUsed) {
        double regen = energyUsed * (regenPercent / 100.0);
        batteryKWh = Math.min(batteryCapacityKWh, batteryKWh + regen);
    }

    @Override
    protected Optional<String> autopilotBlockReason() {
        Optional<String> baseReason = super.autopilotBlockReason();
        if (baseReason.isPresent()) {
            return baseReason;
        }
        if (batteryKWh < batteryCapacityKWh * MIN_CHARGE_RATIO_FOR_AUTOPILOT) {
            return Optional.of("Enerji azdır (min " + Math.round(MIN_CHARGE_RATIO_FOR_AUTOPILOT * 100)
                    + "%) — avtopilotu aktivləşdirmək mümkün deyil!");
        }
        return Optional.empty();
    }

    public double getBatteryKWh() {
        return batteryKWh;
    }

    public double getBatteryCapacityKWh() {
        return batteryCapacityKWh;
    }

    public double getConsumptionKWhPer100Km() {
        return consumptionKWhPer100Km;
    }

    public int getRegenPercent() {
        return regenPercent;
    }

    @Override
    public double getEnergyLevel() {
        return batteryKWh;
    }

    @Override
    public double getEnergyCapacity() {
        return batteryCapacityKWh;
    }

    @Override
    public String getEnergyUnit() {
        return "kWh";
    }

    @Override
    public String getEnergyLabel() {
        return "Batareya";
    }
}
