package com.smartatm.exception;

/**
 * Thrown when an ATM record cannot be found for the requested identifier.
 */
public class AtmNotFoundException extends RuntimeException {

    public AtmNotFoundException(String message) {
        super(message);
    }
}
