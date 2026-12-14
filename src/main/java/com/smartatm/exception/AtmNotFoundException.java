package com.smartatm.exception;

/**
 * Thrown when a requested ATM does not exist or is inactive for public/customer access.
 */
public class AtmNotFoundException extends RuntimeException {

    public AtmNotFoundException(String message) {
        super(message);
    }
}
