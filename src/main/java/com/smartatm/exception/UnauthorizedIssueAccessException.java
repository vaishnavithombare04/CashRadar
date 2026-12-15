package com.smartatm.exception;

/**
 * Thrown when a customer attempts to access or modify another customer's complaint.
 */
public class UnauthorizedIssueAccessException extends RuntimeException {

    public UnauthorizedIssueAccessException(String message) {
        super(message);
    }
}
