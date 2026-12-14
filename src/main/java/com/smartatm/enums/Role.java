package com.smartatm.enums;

/**
 * Defines application user roles enforced by Spring Security.
 */
public enum Role {
    ROLE_CUSTOMER("Customer"),
    ROLE_OPS_ADMIN("ATM Operations Administrator"),
    ROLE_SYS_ADMIN("System Administrator");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

