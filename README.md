# OOP Car Simulator

A Java 17 console application that models gasoline and electric cars using
object-oriented design. A user selects a car from a small built-in fleet and
controls it through a text menu: start and stop the engine, drive a distance,
refuel or recharge, change sensor states, and switch autopilot on or off.
Domain rules decide whether each action is allowed.

> **Scope:** this is a console application for practising OOP. It has no web
> interface, REST API, database or persistence. All data is kept in memory and
> resets when the program exits. The user interface text is in Azerbaijani.

## Features

- **Two car types, one hierarchy.** `GasCar` (fuel in litres) and `ElectricCar`
  (battery in kWh) extend the abstract `Car` class.
- **Energy model.** Consumption is calculated per 100 km. A trip is refused if
  there is not enough fuel or battery for it.
- **Refuelling and recharging.** Amounts are capped at tank or battery capacity;
  the amount actually added is returned.
- **Regenerative braking.** Electric cars recover a configurable 0–10% of the
  energy used on each trip.
- **Autopilot rules.** Autopilot can be enabled only when:
  - the engine is running,
  - all five sensors (camera, radar, lidar, GPS, lane assist) work,
  - a gas car has at least 5 L of fuel, or an electric car has at least 15% battery.

  It switches off automatically when a sensor fails, when energy drops below the
  minimum after a trip, or when the engine is stopped.
- **Autopilot efficiency.** With autopilot on, the car uses 5% less energy.
- **Input validation.**
  - Distances and amounts must be positive, finite numbers.
  - The menu asks again on invalid input and accepts a decimal comma (`2,5`).
  - It exits cleanly when input ends (Ctrl+D).
- **Custom exceptions.** `IllegalOperationException` and
  `InsufficientEnergyException` report rule violations.

## Tech Stack

| Technology | Usage |
|---|---|
| Java 17 | Records, switch expressions, pattern matching for `instanceof` |
| Maven | Build, test execution, executable JAR |
| JUnit 5 | Unit tests, including parameterized tests |

The application uses only the Java standard library at runtime.

## Architecture

| Package | Responsibility |
|---|---|
| `models` | Domain model and all business rules |
| `interfaces` | Capability contracts: `Drivable`, `AutoPilotCapable`, `Refuelable`, `Rechargeable` |
| `ui` | `CarMenu`: console menu, input parsing and validation, all output |
| `exceptions` | Custom unchecked exceptions |
| root | `Run`: entry point that builds the demo fleet and starts the menu |

Design decisions:

- **Template Method.** `Car.drive()` is `final` and holds the driving algorithm
  once. Subclasses describe their energy source through hook methods:
  `energyNeededFor`, `consumeEnergy`, `afterDrive` and `autopilotBlockReason`.
- **Overriding with `super`.** `GasCar` and `ElectricCar` extend the base
  autopilot conditions with their own energy thresholds.
- **Immutable value object.** `SensorSuite` is a `record`. Sensor changes go
  through `Car.updateSensors()`, so the car can re-check autopilot safety.
- **No I/O in the domain.** Domain classes return results or throw exceptions;
  only `CarMenu` prints.
- **Testable UI.** `CarMenu` receives its `Scanner` and `PrintStream` through
  the constructor. It depends on the abstract `Car` and the `Refuelable` /
  `Rechargeable` interfaces, not on concrete car classes.

```mermaid
classDiagram
    class Drivable {
        <<interface>>
        +start() boolean
        +stop() boolean
        +drive(double km)
    }
    class AutoPilotCapable {
        <<interface>>
        +enableAutopilot() boolean
        +disableAutopilot() boolean
    }
    class Refuelable {
        <<interface>>
        +refuel(double liters) double
    }
    class Rechargeable {
        <<interface>>
        +recharge(double kWh) double
    }
    class Car {
        <<abstract>>
        +drive(double km)
        +updateSensors(SensorSuite)
        #autopilotBlockReason() Optional~String~
        #energyNeededFor(km)*
        #consumeEnergy(amount)*
        #afterDrive(energyUsed)
    }
    class SensorSuite {
        <<record>>
        +allOk() boolean
    }
    Drivable <|.. Car
    AutoPilotCapable <|.. Car
    Car <|-- GasCar
    Car <|-- ElectricCar
    Refuelable <|.. GasCar
    Rechargeable <|.. ElectricCar
    Car o-- SensorSuite
    CarMenu --> Car
```

## Project Structure

```
src/
├── main/java/aze/edu/itbrains/
│   ├── Run.java                  # Entry point, demo fleet
│   ├── ui/CarMenu.java           # Console menu and input validation
│   ├── models/
│   │   ├── Car.java              # Abstract base class, shared rules
│   │   ├── GasCar.java
│   │   ├── ElectricCar.java
│   │   └── SensorSuite.java      # Immutable record
│   ├── interfaces/               # Drivable, AutoPilotCapable, Refuelable, Rechargeable
│   └── exceptions/               # IllegalOperationException, InsufficientEnergyException
└── test/java/aze/edu/itbrains/
    ├── RunTest.java
    ├── ui/CarMenuTest.java
    └── models/                   # GasCarTest, ElectricCarTest, CarAutopilotTest
```

## Domain Rules

| Rule | Implemented in |
|---|---|
| The engine must be running to drive | `Car.drive` |
| Distances and amounts must be positive, finite numbers | `Car.drive`, `GasCar.refuel`, `ElectricCar.recharge` |
| With autopilot on, 5% less energy is consumed and required | `Car.drive` |
| Stopping the engine turns autopilot off | `Car.stop` |
| Autopilot requires a running engine and all sensors working | `Car.autopilotBlockReason` |
| Gas car autopilot requires at least 5 L of fuel | `GasCar.autopilotBlockReason` |
| Electric car autopilot requires at least 15% battery | `ElectricCar.autopilotBlockReason` |
| Autopilot switches off when its conditions stop holding | `Car.drive`, `Car.updateSensors` |
| New gas cars start half full; new electric cars start at 60% | constructors |
| Electric cars recover 0–10% of the energy used per trip | `ElectricCar.afterDrive` |
| Brand, model, year, capacities, consumption and sensors are validated | constructors |

## Console Menu

| Option | Action |
|---|---|
| 1 | Select a car |
| 2 | Start the engine |
| 3 | Stop the engine |
| 4 | Drive a distance (km) |
| 5 | Refuel (gas cars only) |
| 6 | Recharge (electric cars only) |
| 7 | Enable autopilot |
| 8 | Disable autopilot |
| 9 | Change sensor states (`true` / `false`) |
| 0 | Exit |

Demo fleet (`Run.createDemoFleet()`):

| Car | Type | Capacity | Consumption | Sensors |
|---|---|---|---|---|
| Mercedes-Benz S-Class (2018) | Gas | 75 L | 18 L/100 km | All working |
| Tesla Model Y (2022) | Electric, 5% regeneration | 75 kWh | 16 kWh/100 km | Lidar faulty |
| Kia Sorento (2019) | Gas | 80 L | 15 L/100 km | Radar and lidar faulty |

## Getting Started

**Requirements:** JDK 17+ and Maven 3.x.

Build and run the tests:

```bash
mvn clean package
```

Start the application:

```bash
java -jar target/OOPCar-1.0-SNAPSHOT.jar
```

Alternatively, open the project in IntelliJ IDEA as a Maven project and run
`aze.edu.itbrains.Run`.

> If Azerbaijani letters (`ə`, `ş`, `ç`) appear as `?`, switch your console to
> UTF-8. On Java 18+ you can also run with `-Dstdout.encoding=UTF-8`.

## Testing

```bash
mvn test
```

The suite has 45 JUnit 5 test methods, which run as 58 test cases (parameterized
tests count once per input). They cover:

- fuel and battery consumption, refuelling, recharging and regeneration
- rejection of zero, negative, `NaN` and infinite values
- every autopilot rule, including automatic switch-off
- constructor validation
- the console menu: invalid choices and car numbers, re-prompting on bad input,
  end of input, and refuel/recharge availability per car type

## Possible Next Steps

- Expose the domain model through a Spring Boot REST API
- Persist cars and trips in a database
- Allow users to add their own cars instead of using the fixed demo fleet
