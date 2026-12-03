package aze.edu.itbrains.exceptions;

import java.io.Serial;

public class IllegalOperationException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public IllegalOperationException(String message) {
        super(message);
    }
}
