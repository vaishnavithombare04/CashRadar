package com.smartatm.enums;

/**
 * Represents the operational state of an ATM location.
 */
public enum OperationalStatus {
    ACTIVE("Active"),
    OUT_OF_SERVICE("Out of Service"),
    TEMPORARILY_CLOSED("Temporarily Closed");

    private final String displayName;

    OperationalStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
