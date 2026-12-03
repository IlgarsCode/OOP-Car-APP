package aze.edu.itbrains.ui;

import aze.edu.itbrains.exceptions.IllegalOperationException;
import aze.edu.itbrains.exceptions.InsufficientEnergyException;
import aze.edu.itbrains.interfaces.Rechargeable;
import aze.edu.itbrains.interfaces.Refuelable;
import aze.edu.itbrains.models.Car;
import aze.edu.itbrains.models.SensorSuite;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Text menu that lets the user control a fleet of cars.
 * Input and output are injected, so the menu can be tested without a real console.
 */
public class CarMenu {

    private final Scanner in;
    private final PrintStream out;
    private final List<Car> cars;
    private Car selected;

    public CarMenu(Scanner in, PrintStream out, List<Car> cars) {
        if (cars == null || cars.isEmpty()) {
            throw new IllegalArgumentException("Ən azı bir maşın olmalıdır!");
        }
        this.in = in;
        this.out = out;
        this.cars = List.copyOf(cars);
    }

    /** Runs the menu until the user chooses exit or the input ends. */
    public void run() {
        boolean exit = false;
        while (!exit) {
            printMenu();
            try {
                exit = handle(readInt("Seçiminiz: "));
                if (!exit && selected != null) {
                    out.println("\nCari status: " + selected);
                }
            } catch (EndOfInputException e) {
                out.println("\nGiriş bitdi. Çıxılır...");
                exit = true;
            } catch (InsufficientEnergyException | IllegalOperationException | IllegalArgumentException e) {
                out.println("Xəta: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        out.println("\n=== MAŞIN MENYUSU ===");
        out.println("1) Maşını seç");
        out.println("2) Mühərriki işə sal");
        out.println("3) Mühərriki söndür");
        out.println("4) Sür");
        out.println("5) Yanacaq doldur (yalnız benzinli maşın)");
        out.println("6) Batareyanı şarj et (yalnız elektrik maşını)");
        out.println("7) Avtopilotu aktivləşdir");
        out.println("8) Avtopilotu söndür");
        out.println("9) Sensorları dəyiş");
        out.println("0) Çıx");
    }

    /** @return {@code true} when the user chose to exit */
    private boolean handle(int choice) {
        switch (choice) {
            case 1 -> selectCar();
            case 2 -> startEngine();
            case 3 -> stopEngine();
            case 4 -> drive();
            case 5 -> refuel();
            case 6 -> recharge();
            case 7 -> enableAutopilot();
            case 8 -> disableAutopilot();
            case 9 -> changeSensors();
            case 0 -> {
                out.println("Çıxılır...");
                return true;
            }
            default -> out.println("Yanlış seçim! 0 ilə 9 arasında rəqəm daxil edin.");
        }
        return false;
    }

    private void selectCar() {
        out.println("\nMövcud maşınlar:");
        for (int i = 0; i < cars.size(); i++) {
            out.printf("%d) %s%n", i + 1, cars.get(i));
        }
        int index = readInt("Seç (nömrə): ") - 1;
        if (index < 0 || index >= cars.size()) {
            throw new IllegalOperationException("Yanlış dəyər! 1 ilə " + cars.size() + " arasında nömrə seçin.");
        }
        selected = cars.get(index);
        out.println("Seçildi: " + selected);
    }

    private void startEngine() {
        Car car = requireSelected();
        out.println(car.getBrand() + (car.start() ? " işə salındı" : " artıq işdədir"));
    }

    private void stopEngine() {
        Car car = requireSelected();
        out.println(car.getBrand() + (car.stop() ? " dayandı" : " artıq dayanıb"));
    }

    private void drive() {
        Car car = requireSelected();
        double km = readPositiveDouble("Neçə km sürmək istəyirsən: ");
        boolean autopilotWasOn = car.isAutopilotOn();
        car.drive(km);
        out.printf("%s %.1f km getdi. Qalan enerji: %.2f %s%n",
                car.getBrand(), km, car.getEnergyLevel(), car.getEnergyUnit());
        warnIfAutopilotSwitchedOff(car, autopilotWasOn);
    }

    private void refuel() {
        Car car = requireSelected();
        if (!(car instanceof Refuelable refuelable)) {
            out.println("Bu əməliyyat yalnız benzinli maşınlar üçün keçərlidir!");
            return;
        }
        double liters = readPositiveDouble("Neçə litr yanacaq əlavə etmək istəyirsən: ");
        double added = refuelable.refuel(liters);
        if (added < liters) {
            out.printf("Depo tam doldu. Əlavə edildi: %.2f L%n", added);
        } else {
            out.printf("%.1f L yanacaq əlavə edildi. Hazırda: %.2f L%n", added, car.getEnergyLevel());
        }
    }

    private void recharge() {
        Car car = requireSelected();
        if (!(car instanceof Rechargeable rechargeable)) {
            out.println("Bu əməliyyat yalnız elektrik maşınları üçündür!");
            return;
        }
        double kWh = readPositiveDouble("Neçə kWh enerji əlavə etmək istəyirsən: ");
        double added = rechargeable.recharge(kWh);
        if (added < kWh) {
            out.printf("Batareya tam doldu. Əlavə edildi: %.2f kWh%n", added);
        } else {
            out.printf("%.1f kWh enerji əlavə edildi. Hazırda: %.2f kWh%n", added, car.getEnergyLevel());
        }
    }

    private void enableAutopilot() {
        Car car = requireSelected();
        out.println(car.enableAutopilot() ? "Avtopilot aktivləşdirildi" : "Avtopilot artıq aktivdir");
    }

    private void disableAutopilot() {
        Car car = requireSelected();
        out.println(car.disableAutopilot() ? "Avtopilot söndürüldü" : "Avtopilot onsuz da bağlıdır");
    }

    private void changeSensors() {
        Car car = requireSelected();
        out.println("Cari sensor vəziyyəti: " + car.getSensors());
        SensorSuite updated = new SensorSuite(
                readBoolean("Kamera (true/false): "),
                readBoolean("Radar (true/false): "),
                readBoolean("Lidar (true/false): "),
                readBoolean("GPS (true/false): "),
                readBoolean("Lane Assist (true/false): "));
        boolean autopilotWasOn = car.isAutopilotOn();
        car.updateSensors(updated);
        out.println("Sensorlar yeniləndi: " + updated);
        warnIfAutopilotSwitchedOff(car, autopilotWasOn);
    }

    private void warnIfAutopilotSwitchedOff(Car car, boolean wasOn) {
        if (wasOn && !car.isAutopilotOn()) {
            out.println("Diqqət: avtopilot şərtləri artıq ödənmir — avtopilot avtomatik söndürüldü.");
        }
    }

    private Car requireSelected() {
        if (selected == null) {
            throw new IllegalOperationException("Əvvəlcə maşın seç!");
        }
        return selected;
    }

    // ---- input helpers: re-prompt on invalid input, stop cleanly when the input ends ----

    private String readLine(String prompt) {
        out.print(prompt);
        if (!in.hasNextLine()) {
            throw new EndOfInputException();
        }
        return in.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                out.println("Zəhmət olmasa tam ədəd daxil edin.");
            }
        }
    }

    private double readPositiveDouble(String prompt) {
        while (true) {
            String line = readLine(prompt).replace(',', '.');
            try {
                double value = Double.parseDouble(line);
                if (value > 0 && Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            out.println("Zəhmət olmasa müsbət ədəd daxil edin (məsələn 12.5).");
        }
    }

    private boolean readBoolean(String prompt) {
        while (true) {
            String line = readLine(prompt).toLowerCase(Locale.ROOT);
            if (line.equals("true")) {
                return true;
            }
            if (line.equals("false")) {
                return false;
            }
            out.println("Zəhmət olmasa yalnız true və ya false yazın.");
        }
    }

    /** Thrown when standard input is closed (e.g. Ctrl+D), so the menu can stop instead of looping. */
    private static final class EndOfInputException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        EndOfInputException() {
            super(null, null, false, false);
        }
    }
}
