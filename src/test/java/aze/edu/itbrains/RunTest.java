package aze.edu.itbrains;

import aze.edu.itbrains.models.Car;
import aze.edu.itbrains.models.ElectricCar;
import aze.edu.itbrains.models.GasCar;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class RunTest {

    @Test
    void demoFleetHasTwoGasCarsAndOneElectricCar() {
        List<Car> fleet = Run.createDemoFleet();

        assertEquals(3, fleet.size());
        assertInstanceOf(GasCar.class, fleet.get(0));
        assertInstanceOf(ElectricCar.class, fleet.get(1));
        assertInstanceOf(GasCar.class, fleet.get(2));
    }
}
