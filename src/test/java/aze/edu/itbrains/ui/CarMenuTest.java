package aze.edu.itbrains.ui;

import aze.edu.itbrains.models.Car;
import aze.edu.itbrains.models.ElectricCar;
import aze.edu.itbrains.models.GasCar;
import aze.edu.itbrains.models.SensorSuite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarMenuTest {

    private static final double DELTA = 1e-9;

    private GasCar gasCar;
    private ElectricCar electricCar;

    @BeforeEach
    void setUp() {
        gasCar = new GasCar("Mercedes-Benz", "S-Class", 2018, SensorSuite.allWorking(), 75, 18);
        electricCar = new ElectricCar("Tesla", "Model Y", 2022, SensorSuite.allWorking(), 75, 16, 5);
    }

    /** Runs the menu with the given lines as keyboard input and returns everything it printed. */
    private String run(String... lines) {
        String input = lines.length == 0 ? "" : String.join("\n", lines) + "\n";
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        List<Car> cars = List.of(gasCar, electricCar);

        assertTimeoutPreemptively(Duration.ofSeconds(5),
                () -> new CarMenu(new Scanner(input), out, cars).run());
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void exitsWhenUserChoosesZero() {
        String output = run("0");

        assertTrue(output.contains("Çıxılır..."));
    }

    @Test
    void exitsCleanlyWhenInputEnds() {
        String output = run("1", "1");

        assertTrue(output.contains("Giriş bitdi"));
    }

    @Test
    void exitsCleanlyOnEmptyInput() {
        String output = run();

        assertTrue(output.contains("Giriş bitdi"));
    }

    @Test
    void invalidCarNumberKeepsPreviousSelection() {
        // select car 1, try invalid number 9, then start the engine
        String output = run("1", "1", "1", "9", "2", "0");

        assertTrue(output.contains("Yanlış dəyər!"));
        assertTrue(gasCar.isRunning());
        assertFalse(output.contains("out of bounds"));
    }

    @Test
    void actionsRequireSelectedCar() {
        String output = run("2", "0");

        assertTrue(output.contains("Əvvəlcə maşın seç!"));
    }

    @Test
    void nonNumericMenuChoiceIsRePrompted() {
        String output = run("abc", "0");

        assertTrue(output.contains("Zəhmət olmasa tam ədəd daxil edin."));
        assertFalse(output.contains("For input string"));
    }

    @Test
    void invalidDistanceIsRePromptedUntilPositive() {
        // select, start, drive: -1000 and NaN are refused, then 10 km is driven
        String output = run("1", "1", "2", "4", "-1000", "NaN", "10", "0");

        assertTrue(output.contains("Zəhmət olmasa müsbət ədəd daxil edin"));
        assertEquals(10, gasCar.getOdometerKm(), DELTA);
    }

    @Test
    void decimalCommaIsAccepted() {
        run("1", "1", "5", "2,5", "0");

        assertEquals(37.5 + 2.5, gasCar.getFuelLiters(), DELTA);
    }

    @Test
    void refuelIsRefusedForElectricCar() {
        String output = run("1", "2", "5", "0");

        assertTrue(output.contains("yalnız benzinli maşınlar üçün"));
    }

    @Test
    void rechargeWorksForElectricCar() {
        run("1", "2", "6", "10", "0");

        assertEquals(45 + 10, electricCar.getBatteryKWh(), DELTA);
    }

    @Test
    void invalidSensorValueIsRePrompted() {
        String output = run("1", "1", "9", "yes", "true", "true", "true", "true", "true", "0");

        assertTrue(output.contains("Zəhmət olmasa yalnız true və ya false yazın."));
        assertTrue(gasCar.getSensors().allOk());
    }

    @Test
    void sensorFailureSwitchesAutopilotOffAndWarnsUser() {
        String output = run("1", "1", "2", "7", "9", "true", "false", "true", "true", "true", "0");

        assertTrue(output.contains("Avtopilot aktivləşdirildi"));
        assertTrue(output.contains("avtopilot avtomatik söndürüldü"));
        assertFalse(gasCar.isAutopilotOn());
    }
}
