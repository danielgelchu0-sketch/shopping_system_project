package com.shopping.model;

import java.util.Objects;

/**
 * Abstract base class for all persistent domain entities.
 * Upgraded from Year-1 Entity.java to support MySQL integer PKs plus
 * human-readable codes (e.g., C001, P001, O001, PAY001).
 *
 * Demonstrates: ABSTRACTION and ENCAPSULATION.
 */
public abstract class Entity {

    private int id;
    private String code;

    protected Entity() {
    }

    protected Entity(int id, String code) {
        this.id = id;
        this.code = code;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    /** Short entity type label (e.g., "Product", "Customer", "Order"). */
    public abstract String getEntityType();

    /** Human-readable title for UI headers and confirmation dialogs. */
    public abstract String getDisplayTitle();

    /** Concise single-line summary useful for logs and previews. */
    public abstract String getSummary();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entity other = (Entity) o;
        if (this.id > 0 && other.id > 0) {
            return this.id == other.id;
        }
        return Objects.equals(this.code, other.code);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Objects.hash(getClass(), id) : Objects.hash(getClass(), code);
    }
}
