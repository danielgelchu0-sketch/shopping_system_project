package com.shopping.model;

/**
 * Role-Based Access Control (RBAC) roles supported by the system.
 */
public enum Role {
    ADMIN("Admin"),
    CUSTOMER("Customer");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromDb(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Role value cannot be null");
        }
        return Role.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return displayName;
    }
}
