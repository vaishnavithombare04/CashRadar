package com.smartatm.exception;

/**
 * Thrown when a user attempts to register with an email address that already exists.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }
}

