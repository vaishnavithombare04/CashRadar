package com.smartatm.enums;

/**
 * Categories of ATM issues that customers can report.
 */
public enum IssueType {
    ATM_OUT_OF_SERVICE("ATM Out of Service"),
    CASH_UNAVAILABLE("Cash Unavailable"),
    CASH_NOT_DISPENSED("Cash Not Dispensed"),
    OTHER("Other");

    private final String displayName;

    IssueType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
