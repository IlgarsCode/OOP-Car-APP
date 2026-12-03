package aze.edu.itbrains.exceptions;

import java.io.Serial;

public class InsufficientEnergyException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public InsufficientEnergyException(String message) {
        super(message);
    }
}
