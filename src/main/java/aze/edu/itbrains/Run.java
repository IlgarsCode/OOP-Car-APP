package aze.edu.itbrains;

import aze.edu.itbrains.models.Car;
import aze.edu.itbrains.models.ElectricCar;
import aze.edu.itbrains.models.GasCar;
import aze.edu.itbrains.models.SensorSuite;
import aze.edu.itbrains.ui.CarMenu;

import java.util.List;
import java.util.Scanner;

/** Application entry point: builds the demo fleet and starts the console menu. */
public final class Run {

    private Run() {
    }

    public static void main(String[] args) {
        new CarMenu(new Scanner(System.in), System.out, createDemoFleet()).run();
    }

    static List<Car> createDemoFleet() {
        return List.of(
                new GasCar("Mercedes-Benz", "S-Class", 2018,
                        new SensorSuite(true, true, true, true, true), 75, 18),
                new ElectricCar("Tesla", "Model Y", 2022,
                        new SensorSuite(true, true, false, true, true), 75, 16, 5),
                new GasCar("Kia", "Sorento", 2019,
                        new SensorSuite(true, false, false, true, true), 80, 15));
    }
}
