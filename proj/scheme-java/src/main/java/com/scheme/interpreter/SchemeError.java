package com.scheme.interpreter;

/**
 * Exception indicating an error in a Scheme program.
 */
public class SchemeError extends RuntimeException {
    public SchemeError(String message) {
        super(message);
    }

    public SchemeError(String message, Throwable cause) {
        super(message, cause);
    }

    public SchemeError(Throwable cause) {
        super(cause);
    }
}
