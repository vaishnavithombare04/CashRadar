package com.smartatm.exception;

/**
 * Thrown when an administrator attempts to create or update an ATM with an atmCode that already exists.
 */
public class DuplicateAtmCodeException extends RuntimeException {

    public DuplicateAtmCodeException(String message) {
        super(message);
    }
}
