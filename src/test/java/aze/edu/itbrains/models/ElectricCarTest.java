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

class ElectricCarTest {

    private static final double DELTA = 1e-9;

    /** 50 kWh battery, 20 kWh/100 km, 10% regeneration, starts with 30 kWh. */
    private ElectricCar car;

    @BeforeEach
    void setUp() {
        car = new ElectricCar("Tesla", "Model Y", 2022, SensorSuite.allWorking(), 50, 20, 10);
    }

    @Test
    void startsWithSixtyPercentCharge() {
        assertEquals(30, car.getBatteryKWh(), DELTA);
    }

    @Test
    void driveUsesEnergyAndRegeneratesPartOfIt() {
        car.start();
        car.drive(100); // uses 20 kWh, regenerates 10% of it = 2 kWh

        assertEquals(12, car.getBatteryKWh(), DELTA);
        assertEquals(100, car.getOdometerKm(), DELTA);
    }

    @Test
    void driveWithoutEnoughBatteryThrows() {
        car.start();

        InsufficientEnergyException e = assertThrows(InsufficientEnergyException.class, () -> car.drive(151));
        assertEquals("Batareya çatmır!", e.getMessage());
        assertEquals(30, car.getBatteryKWh(), DELTA);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -50, Double.NaN})
    void driveRejectsInvalidDistance(double km) {
        car.start();

        assertThrows(IllegalArgumentException.class, () -> car.drive(km));
        assertEquals(30, car.getBatteryKWh(), DELTA);
    }

    @Test
    void rechargeIsCappedAtCapacity() {
        assertEquals(5, car.recharge(5), DELTA);
        assertEquals(35, car.getBatteryKWh(), DELTA);

        assertEquals(15, car.recharge(100), DELTA);
        assertEquals(50, car.getBatteryKWh(), DELTA);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, Double.NaN, Double.POSITIVE_INFINITY})
    void rechargeRejectsInvalidAmounts(double kWh) {
        assertThrows(IllegalArgumentException.class, () -> car.recharge(kWh));
        assertEquals(30, car.getBatteryKWh(), DELTA);
    }

    @Test
    void autopilotNeedsFifteenPercentCharge() {
        car.start();
        car.drive(140); // uses 28 kWh, regenerates 2.8 kWh: 4.8 kWh left (< 7.5 kWh)

        IllegalOperationException e = assertThrows(IllegalOperationException.class, car::enableAutopilot);
        assertTrue(e.getMessage().contains("Enerji azdır"));
    }

    @Test
    void autopilotSwitchesOffWhenChargeDropsBelowMinimum() {
        car.start();
        car.enableAutopilot();

        car.drive(140);

        assertFalse(car.isAutopilotOn());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 11})
    void constructorRejectsRegenPercentOutsideRange(int regenPercent) {
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricCar("Tesla", "Model 3", 2022, SensorSuite.allWorking(), 50, 15, regenPercent));
    }
}
