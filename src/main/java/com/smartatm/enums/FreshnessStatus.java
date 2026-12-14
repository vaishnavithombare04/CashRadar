package com.smartatm.enums;

/**
 * Indicates how recent an ATM's latest cash availability update is
 * relative to the configured freshness threshold.
 */
public enum FreshnessStatus {
    RECENTLY_UPDATED("Recently Updated"),
    OUTDATED("Update May Be Old"),
    NOT_AVAILABLE("Not Available / No Update Recorded");

    private final String displayLabel;

    FreshnessStatus(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }
}
