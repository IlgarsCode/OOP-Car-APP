package aze.edu.itbrains.interfaces;

public interface AutoPilotCapable {

    /** @return {@code true} if autopilot was switched on, {@code false} if it was already on */
    boolean enableAutopilot();

    /** @return {@code true} if autopilot was switched off, {@code false} if it was already off */
    boolean disableAutopilot();

    boolean isAutopilotOn();
}
