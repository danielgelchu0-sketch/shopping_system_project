package com.shopping.model;

/**
 * Product category entity mapped to the categories table.
 */
public class Category extends Entity {

    private String name;
    private String description;

    public Category() {
    }

    public Category(int id, String name, String description) {
        super(id, "CAT" + id);
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String getEntityType() {
        return "Category";
    }

    @Override
    public String getDisplayTitle() {
        return name;
    }

    @Override
    public String getSummary() {
        return name + (description != null && !description.isBlank() ? " - " + description : "");
    }

    @Override
    public String toString() {
        return name;
    }
}
