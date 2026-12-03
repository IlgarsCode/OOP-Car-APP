package aze.edu.itbrains.models;

import aze.edu.itbrains.exceptions.IllegalOperationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Engine and autopilot rules shared by every car, tested through {@link GasCar}. */
class CarAutopilotTest {

    private GasCar car;

    @BeforeEach
    void setUp() {
        car = new GasCar("Mercedes-Benz", "S-Class", 2018, SensorSuite.allWorking(), 75, 18);
    }

    @Test
    void startAndStopReportWhetherStateChanged() {
        assertTrue(car.start());
        assertFalse(car.start());
        assertTrue(car.stop());
        assertFalse(car.stop());
    }

    @Test
    void autopilotRequiresRunningEngine() {
        IllegalOperationException e = assertThrows(IllegalOperationException.class, car::enableAutopilot);
        assertEquals("Avtopilot yalnız avtomobil işlək olanda aktivləşə bilər", e.getMessage());
    }

    @Test
    void autopilotRequiresAllSensors() {
        car.start();
        car.updateSensors(new SensorSuite(true, true, false, true, true));

        assertThrows(IllegalOperationException.class, car::enableAutopilot);
        assertFalse(car.isAutopilotOn());
    }

    @Test
    void enableAndDisableReportWhetherStateChanged() {
        car.start();

        assertTrue(car.enableAutopilot());
        assertFalse(car.enableAutopilot());
        assertTrue(car.disableAutopilot());
        assertFalse(car.disableAutopilot());
    }

    @Test
    void stoppingTheEngineSwitchesAutopilotOff() {
        car.start();
        car.enableAutopilot();

        car.stop();

        assertFalse(car.isAutopilotOn());
    }

    @Test
    void sensorFailureSwitchesAutopilotOff() {
        car.start();
        car.enableAutopilot();

        car.updateSensors(new SensorSuite(true, false, true, true, true));

        assertFalse(car.isAutopilotOn());
    }

    @Test
    void healthySensorUpdateKeepsAutopilotOn() {
        car.start();
        car.enableAutopilot();

        car.updateSensors(SensorSuite.allWorking());

        assertTrue(car.isAutopilotOn());
    }

    @Test
    void updateSensorsRejectsNull() {
        assertThrows(NullPointerException.class, () -> car.updateSensors(null));
    }

    @Test
    void sensorSuiteAllOkOnlyWhenEverySensorWorks() {
        assertTrue(SensorSuite.allWorking().allOk());
        assertFalse(new SensorSuite(false, true, true, true, true).allOk());
        assertFalse(new SensorSuite(true, true, true, true, false).allOk());
    }
}
