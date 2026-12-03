package aze.edu.itbrains.interfaces;

public interface Refuelable {

    /** @return the litres actually added (capped at the tank capacity) */
    double refuel(double liters);
}
