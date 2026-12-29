package com.shopping.model;

/**
 * Lifecycle states of a customer order.
 */
public enum OrderStatus {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Customers may only cancel orders that have not yet shipped or completed. */
    public boolean canCustomerCancel() {
        return this == PENDING || this == CONFIRMED;
    }

    /** Stock should only be restored when transitioning from a non-cancelled state. */
    public boolean holdsStock() {
        return this != CANCELLED;
    }

    public static OrderStatus fromDb(String value) {
        return OrderStatus.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return displayName;
    }
}
