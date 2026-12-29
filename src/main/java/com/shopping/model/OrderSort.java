package com.shopping.model;

/**
 * Whitelisted sort options for order queries (prevents SQL injection in ORDER BY).
 */
public enum OrderSort {
    DATE_DESC("Date (Newest First)", "o.order_date DESC, o.id DESC"),
    DATE_ASC("Date (Oldest First)", "o.order_date ASC, o.id ASC"),
    TOTAL_DESC("Total (High - Low)", "o.total_cost DESC"),
    TOTAL_ASC("Total (Low - High)", "o.total_cost ASC"),
    STATUS_ASC("Status (A - Z)", "o.status ASC, o.order_date DESC"),
    CUSTOMER_ASC("Customer (A - Z)", "u.full_name ASC, o.order_date DESC");

    private final String label;
    private final String sqlOrderBy;

    OrderSort(String label, String sqlOrderBy) {
        this.label = label;
        this.sqlOrderBy = sqlOrderBy;
    }

    public String getLabel() {
        return label;
    }

    public String getSqlOrderBy() {
        return sqlOrderBy;
    }

    @Override
    public String toString() {
        return label;
    }
}
