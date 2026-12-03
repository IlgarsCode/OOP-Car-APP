package aze.edu.itbrains.interfaces;

public interface Drivable {

    /** @return {@code true} if the engine was started, {@code false} if it was already running */
    boolean start();

    /** @return {@code true} if the engine was stopped, {@code false} if it was already stopped */
    boolean stop();

    /** Drives the given positive distance in kilometres. */
    void drive(double km);

    boolean isRunning();
}
