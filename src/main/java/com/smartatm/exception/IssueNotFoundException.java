package com.smartatm.exception;

/**
 * Thrown when a requested issue complaint cannot be found.
 */
public class IssueNotFoundException extends RuntimeException {

    public IssueNotFoundException(String message) {
        super(message);
    }
}
