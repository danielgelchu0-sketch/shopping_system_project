package com.shopping.model;

/**
 * Whitelisted sort options for product queries (prevents SQL injection in ORDER BY).
 */
public enum ProductSort {
    NAME_ASC("Name (A - Z)", "p.name ASC"),
    NAME_DESC("Name (Z - A)", "p.name DESC"),
    PRICE_ASC("Price (Low - High)", "p.price ASC"),
    PRICE_DESC("Price (High - Low)", "p.price DESC"),
    STOCK_ASC("Stock (Low - High)", "p.stock ASC"),
    STOCK_DESC("Stock (High - Low)", "p.stock DESC"),
    CATEGORY_ASC("Category (A - Z)", "c.name ASC, p.name ASC"),
    NEWEST("Newest First", "p.created_at DESC, p.id DESC");

    private final String label;
    private final String sqlOrderBy;

    ProductSort(String label, String sqlOrderBy) {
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
