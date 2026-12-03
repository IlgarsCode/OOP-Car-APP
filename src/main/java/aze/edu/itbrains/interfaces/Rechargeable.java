package aze.edu.itbrains.interfaces;

public interface Rechargeable {

    /** @return the kWh actually added (capped at the battery capacity) */
    double recharge(double kWh);
}
