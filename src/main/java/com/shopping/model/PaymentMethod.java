package com.shopping.model;

/**
 * Supported payment methods recorded on checkout.
 */
public enum PaymentMethod {
    CASH_ON_DELIVERY("Cash on Delivery"),
    TELEBIRR("Telebirr / Mobile Money"),
    BANK_TRANSFER("Bank Transfer"),
    CARD("Debit / Credit Card");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Cash on Delivery starts as PENDING; electronic methods are recorded as PAID upon reference entry. */
    public PaymentStatus defaultCheckoutStatus() {
        return this == CASH_ON_DELIVERY ? PaymentStatus.PENDING : PaymentStatus.PAID;
    }

    public static PaymentMethod fromDb(String value) {
        return PaymentMethod.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return displayName;
    }
}
