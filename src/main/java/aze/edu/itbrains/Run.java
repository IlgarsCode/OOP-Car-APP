package aze.edu.itbrains;

import aze.edu.itbrains.exceptions.IllegalOperationException;
import aze.edu.itbrains.exceptions.InsufficientEnergyException;
import aze.edu.itbrains.interfaces.Car;
import aze.edu.itbrains.models.ElectricCar;
import aze.edu.itbrains.models.GasCar;
import aze.edu.itbrains.models.SensorSuite;

import java.util.*;

public class Run {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        SensorSuite sensor1 = new SensorSuite(true, true, true, true, true);
        SensorSuite sensor2 = new SensorSuite(true, true, false, true, true);
        SensorSuite sensor3 = new SensorSuite(true, false, false, true, true);

        List<Car> cars = new ArrayList<>();
        cars.add(new GasCar("Mercedes-Benz", "S-Class", 2018, sensor1, 75, 18));
        cars.add(new ElectricCar("Tesla", "Model Y", 2022, sensor2, 50, 3, 5));
        cars.add(new GasCar("Kia", "Sorento", 2019, sensor3, 80, 15));

        int selectedIndex = -1;
        boolean exit = false;

        while (!exit) {
            try {
                System.out.println("\n=== CAR MENU ===");
                System.out.println("1) Maşını seç");
                System.out.println("2) Start");
                System.out.println("3) Stop");
                System.out.println("4) Drive");
                System.out.println("5) Refuel (yalnız GasCar)");
                System.out.println("6) Recharge (yalnız ElectricCar)");
                System.out.println("7) Enable Autopilot");
                System.out.println("8) Disable Autopilot");
                System.out.println("9) Sensorları dəyiş");
                System.out.println("0) Çıx");
                System.out.print("Seçiminiz: ");
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1 -> {
                        System.out.println("\nMövcud Maşınlar:");
                        for (int i = 0; i < cars.size(); i++) {
                            System.out.printf("%d) %s\n", i + 1, cars.get(i));
                        }
                        System.out.print("Seç (index): ");
                        selectedIndex = Integer.parseInt(sc.nextLine()) - 1;
                        if (selectedIndex < 0 || selectedIndex >= cars.size())
                            throw new IllegalOperationException("Yanlış dəyər!");
                        System.out.println("Seçildi: " + cars.get(selectedIndex));
                    }

                    case 2 -> {
                        checkSelected(selectedIndex);
                        cars.get(selectedIndex).start();
                    }

                    case 3 -> {
                        checkSelected(selectedIndex);
                        cars.get(selectedIndex).stop();
                    }

                    case 4 -> {
                        checkSelected(selectedIndex);
                        System.out.print("Neçə km sürmək istəyirsən: ");
                        double km = Double.parseDouble(sc.nextLine());
                        cars.get(selectedIndex).drive(km);
                    }

                    case 5 -> {
                        checkSelected(selectedIndex);
                        Car c = cars.get(selectedIndex);
                        if (c instanceof GasCar gasCar) {
                            System.out.print("Neçə litr yanacaq əlavə etmək istəyirsən: ");
                            double liters = Double.parseDouble(sc.nextLine());
                            gasCar.refuel(liters);
                        } else {
                            System.out.println("Bu əməliyyat yalnız benzinli maşınlar üçün keçərlidir!");
                        }
                    }

                    case 6 -> {
                        checkSelected(selectedIndex);
                        Car c = cars.get(selectedIndex);
                        if (c instanceof ElectricCar eCar) {
                            System.out.print("Neçə kWh enerji əlavə etmək istəyirsən: ");
                            double kWh = Double.parseDouble(sc.nextLine());
                            eCar.recharge(kWh);
                        } else {
                            System.out.println("Bu əməliyyat yalnız elektrik maşınları üçündür!");
                        }
                    }

                    case 7 -> {
                        checkSelected(selectedIndex);
                        cars.get(selectedIndex).enableAutopilot();
                    }

                    case 8 -> {
                        checkSelected(selectedIndex);
                        cars.get(selectedIndex).disableAutopilot();
                    }

                    case 9 -> {
                        checkSelected(selectedIndex);
                        Car c = cars.get(selectedIndex);
                        SensorSuite s = c.getSensors();

                        System.out.println("Cari sensor vəziyyəti: " + s);
                        System.out.print("Kamera (true/false): ");
                        s.setCameraOk(Boolean.parseBoolean(sc.nextLine()));
                        System.out.print("Radar (true/false): ");
                        s.setRadarOk(Boolean.parseBoolean(sc.nextLine()));
                        System.out.print("Lidar (true/false): ");
                        s.setLidarOk(Boolean.parseBoolean(sc.nextLine()));
                        System.out.print("GPS (true/false): ");
                        s.setGpsOk(Boolean.parseBoolean(sc.nextLine()));
                        System.out.print("Lane Assist (true/false): ");
                        s.setLaneAssistOk(Boolean.parseBoolean(sc.nextLine()));

                        System.out.println("Sensorlar yeniləndi: " + s);
                    }

                    case 0 -> {
                        System.out.println("Çıxılır...");
                        exit = true;
                    }

                    default -> System.out.println("Yanlış seçim!");
                }

                if (!exit && selectedIndex >= 0) {
                    System.out.println("\nCari status: " + cars.get(selectedIndex));
                }

            } catch (InsufficientEnergyException | IllegalOperationException e) {
                System.out.println("Xəta: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Gözlənilməz xəta: " + e.getMessage());
            }
        }
    }

    private static void checkSelected(int selectedIndex) {
        if (selectedIndex < 0) {
            throw new IllegalOperationException("Əvvəlcə maşın seç!");
        }
    }
}

