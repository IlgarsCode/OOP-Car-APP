package aze.edu.itbrains.models;

import aze.edu.itbrains.exceptions.IllegalOperationException;
import aze.edu.itbrains.exceptions.InsufficientEnergyException;
import aze.edu.itbrains.interfaces.AutoPilotCapable;
import aze.edu.itbrains.interfaces.Drivable;

import java.time.Year;
import java.util.Objects;
import java.util.Optional;

/**
 * Common state and rules for every car.
 * <p>
 * The driving algorithm lives here once ({@link #drive(double)} is a template method);
 * subclasses only describe their energy source through the abstract hooks.
 * Domain classes never print: they return results or throw exceptions, and the UI decides what to show.
 */
public abstract class Car implements Drivable, AutoPilotCapable {

    /** With autopilot on, the car uses 5% less energy. */
    public static final double AUTOPILOT_CONSUMPTION_FACTOR = 0.95;

    private static final int FIRST_CAR_YEAR = 1886;

    private final String brand;
    private final String model;
    private final int year;
    private SensorSuite sensors;
    private double odometerKm;
    private boolean running;
    private boolean autopilotOn;

    protected Car(String brand, String model, int year, SensorSuite sensors) {
        this.brand = requireText(brand, "Marka boş ola bilməz!");
        this.model = requireText(model, "Model boş ola bilməz!");
        int maxYear = Year.now().getValue() + 1;
        if (year < FIRST_CAR_YEAR || year > maxYear) {
            throw new IllegalArgumentException(
                    "Buraxılış ili " + FIRST_CAR_YEAR + " ilə " + maxYear + " arasında olmalıdır!");
        }
        this.year = year;
        this.sensors = Objects.requireNonNull(sensors, "Sensorlar boş (null) ola bilməz!");
    }

    /** @return {@code true} if the engine was started, {@code false} if it was already running */
    @Override
    public boolean start() {
        if (running) {
            return false;
        }
        running = true;
        return true;
    }

    /** Stopping the engine always switches autopilot off. */
    @Override
    public boolean stop() {
        if (!running) {
            return false;
        }
        running = false;
        autopilotOn = false;
        return true;
    }

    @Override
    public final void drive(double km) {
        requirePositive(km, "Məsafə müsbət ədəd olmalıdır!");
        if (!running) {
            throw new IllegalOperationException("Maşın işlək deyil!");
        }
        double effectiveKm = autopilotOn ? km * AUTOPILOT_CONSUMPTION_FACTOR : km;
        double needed = energyNeededFor(effectiveKm);
        if (getEnergyLevel() < needed) {
            throw new InsufficientEnergyException(getEnergyLabel() + " çatmır!");
        }
        consumeEnergy(needed);
        odometerKm += km;
        afterDrive(needed);
        disableAutopilotIfUnsafe();
    }

    /**
     * @return {@code true} if autopilot was switched on, {@code false} if it was already on
     * @throws IllegalOperationException if a precondition (running engine, sensors, energy) is not met
     */
    @Override
    public boolean enableAutopilot() {
        if (autopilotOn) {
            return false;
        }
        Optional<String> blockReason = autopilotBlockReason();
        if (blockReason.isPresent()) {
            throw new IllegalOperationException(blockReason.get());
        }
        autopilotOn = true;
        return true;
    }

    @Override
    public boolean disableAutopilot() {
        if (!autopilotOn) {
            return false;
        }
        autopilotOn = false;
        return true;
    }

    /** Replaces the sensor readings; autopilot is switched off if the new readings make it unsafe. */
    public void updateSensors(SensorSuite newSensors) {
        this.sensors = Objects.requireNonNull(newSensors, "Sensorlar boş (null) ola bilməz!");
        disableAutopilotIfUnsafe();
    }

    /**
     * Why autopilot cannot be on right now, or empty if it can.
     * Subclasses add their own conditions and must keep the base ones.
     */
    protected Optional<String> autopilotBlockReason() {
        if (!running) {
            return Optional.of("Avtopilot yalnız avtomobil işlək olanda aktivləşə bilər");
        }
        if (!sensors.allOk()) {
            return Optional.of("Sensor xətası: avtopilot aktivləşə bilməz");
        }
        return Optional.empty();
    }

    private void disableAutopilotIfUnsafe() {
        if (autopilotOn && autopilotBlockReason().isPresent()) {
            autopilotOn = false;
        }
    }

    /** Current amount of energy (litres or kWh). */
    public abstract double getEnergyLevel();

    /** Maximum amount of energy (tank or battery capacity). */
    public abstract double getEnergyCapacity();

    /** Unit of the energy amount, e.g. "L" or "kWh". */
    public abstract String getEnergyUnit();

    /** Name of the energy store shown to the user, e.g. "Yanacaq" or "Batareya". */
    public abstract String getEnergyLabel();

    /** Energy needed to drive the given distance at the car's normal consumption. */
    protected abstract double energyNeededFor(double km);

    /** Removes the given amount from the energy store; it is never more than {@link #getEnergyLevel()}. */
    protected abstract void consumeEnergy(double amount);

    /** Hook called after a successful trip with the energy that trip used. Does nothing by default. */
    protected void afterDrive(double energyUsed) {
    }

    protected static double requirePositive(double value, String message) {
        if (!(value > 0) || !Double.isFinite(value)) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutopilotOn() {
        return autopilotOn;
    }

    public double getOdometerKm() {
        return odometerKm;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public SensorSuite getSensors() {
        return sensors;
    }

    @Override
    public String toString() {
        return String.format("%s %s (%d) | Yürüş: %.1f km | Avtopilot: %s | %s: %.2f/%.1f %s",
                brand, model, year, odometerKm, autopilotOn ? "Açıq" : "Bağlı",
                getEnergyLabel(), getEnergyLevel(), getEnergyCapacity(), getEnergyUnit());
    }
}
