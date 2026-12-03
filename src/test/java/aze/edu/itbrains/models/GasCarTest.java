package aze.edu.itbrains.models;

import aze.edu.itbrains.exceptions.IllegalOperationException;
import aze.edu.itbrains.exceptions.InsufficientEnergyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GasCarTest {

    private static final double DELTA = 1e-9;

    /** 80 L tank, 10 L/100 km, starts with 40 L. */
    private GasCar car;

    @BeforeEach
    void setUp() {
        car = new GasCar("Kia", "Sorento", 2019, SensorSuite.allWorking(), 80, 10);
    }

    @Test
    void startsWithHalfTankAndZeroOdometer() {
        assertEquals(40, car.getFuelLiters(), DELTA);
        assertEquals(0, car.getOdometerKm(), DELTA);
        assertFalse(car.isRunning());
    }

    @Test
    void driveRequiresRunningEngine() {
        assertThrows(IllegalOperationException.class, () -> car.drive(10));
    }

    @Test
    void driveConsumesFuelAndAddsDistance() {
        car.start();
        car.drive(100);

        assertEquals(30, car.getFuelLiters(), DELTA);
        assertEquals(100, car.getOdometerKm(), DELTA);
    }

    @Test
    void driveWithoutEnoughFuelThrowsAndChangesNothing() {
        car.start();

        assertThrows(InsufficientEnergyException.class, () -> car.drive(401));
        assertEquals(40, car.getFuelLiters(), DELTA);
        assertEquals(0, car.getOdometerKm(), DELTA);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1000, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void driveRejectsNonPositiveOrNonFiniteDistance(double km) {
        car.start();

        assertThrows(IllegalArgumentException.class, () -> car.drive(km));
        assertEquals(40, car.getFuelLiters(), DELTA);
        assertEquals(0, car.getOdometerKm(), DELTA);
    }

    @Test
    void refuelAddsFuel() {
        assertEquals(10, car.refuel(10), DELTA);
        assertEquals(50, car.getFuelLiters(), DELTA);
    }

    @Test
    void refuelIsCappedAtTankCapacity() {
        assertEquals(40, car.refuel(100), DELTA);
        assertEquals(80, car.getFuelLiters(), DELTA);
        assertEquals(0, car.refuel(5), DELTA);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -5, Double.NaN, Double.POSITIVE_INFINITY})
    void refuelRejectsInvalidAmounts(double liters) {
        assertThrows(IllegalArgumentException.class, () -> car.refuel(liters));
        assertEquals(40, car.getFuelLiters(), DELTA);
    }

    @Test
    void autopilotReducesConsumptionByFivePercent() {
        car.start();
        car.enableAutopilot();
        car.drive(100);

        assertEquals(40 - 10 * Car.AUTOPILOT_CONSUMPTION_FACTOR, car.getFuelLiters(), DELTA);
        assertEquals(100, car.getOdometerKm(), DELTA);
    }

    @Test
    void energyCheckTakesAutopilotDiscountIntoAccount() {
        car.start();
        car.enableAutopilot();

        // 410 km needs 41 L normally, but only 38.95 L with autopilot; 40 L is enough.
        car.drive(410);

        assertEquals(40 - 38.95, car.getFuelLiters(), DELTA);
    }

    @Test
    void autopilotNeedsMinimumFuel() {
        car.start();
        car.drive(360); // 4 L left

        IllegalOperationException e = assertThrows(IllegalOperationException.class, car::enableAutopilot);
        assertTrue(e.getMessage().contains("Yanacaq azdır"));
        assertFalse(car.isAutopilotOn());
    }

    @Test
    void autopilotSwitchesOffWhenFuelDropsBelowMinimum() {
        car.start();
        car.enableAutopilot();

        car.drive(380); // uses 36.1 L, 3.9 L left

        assertFalse(car.isAutopilotOn());
    }

    @Test
    void constructorRejectsInvalidValues() {
        SensorSuite sensors = SensorSuite.allWorking();
        assertThrows(IllegalArgumentException.class, () -> new GasCar("Kia", "Rio", 2019, sensors, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new GasCar("Kia", "Rio", 2019, sensors, 50, -1));
        assertThrows(IllegalArgumentException.class, () -> new GasCar(" ", "Rio", 2019, sensors, 50, 5));
        assertThrows(IllegalArgumentException.class, () -> new GasCar("Kia", null, 2019, sensors, 50, 5));
        assertThrows(IllegalArgumentException.class, () -> new GasCar("Kia", "Rio", 1800, sensors, 50, 5));
        assertThrows(NullPointerException.class, () -> new GasCar("Kia", "Rio", 2019, null, 50, 5));
    }

    @Test
    void toStringShowsFuelAndAutopilotState() {
        assertEquals("Kia Sorento (2019) | Yürüş: 0.0 km | Avtopilot: Bağlı | Yanacaq: 40.00/80.0 L",
                car.toString().replace(',', '.'));
    }
}
