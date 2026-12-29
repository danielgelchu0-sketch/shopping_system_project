package com.shopping.model;

import com.shopping.config.AppConfig;
import com.shopping.util.PricingUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Product catalog entity mapped to the products table.
 * Demonstrates: INHERITANCE, ENCAPSULATION, and POLYMORPHISM.
 */
public class Product extends Entity {

    private int categoryId;
    private String categoryName;
    private String name;
    private String description;
    private BigDecimal price = BigDecimal.ZERO;
    private BigDecimal discountPercent = BigDecimal.ZERO;
    private int stock;
    private String imagePath;
    private boolean active = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Product() {
    }

    public Product(int id, String code, int categoryId, String categoryName,
                   String name, String description, BigDecimal price,
                   BigDecimal discountPercent, int stock, String imagePath, boolean active) {
        super(id, code);
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.name = name;
        this.description = description;
        this.price = PricingUtil.money(price);
        this.discountPercent = discountPercent != null ? discountPercent : BigDecimal.ZERO;
        this.stock = stock;
        this.imagePath = imagePath;
        this.active = active;
    }

    public BigDecimal getDiscountedPrice() {
        return PricingUtil.discountedUnitPrice(price, discountPercent);
    }

    public boolean isInStock() {
        return stock > 0;
    }

    public boolean isLowStock() {
        return stock > 0 && stock <= AppConfig.LOW_STOCK_THRESHOLD;
    }

    public String getAvailabilityLabel() {
        if (stock <= 0) return "Out of Stock";
        if (stock <= AppConfig.LOW_STOCK_THRESHOLD) return "Low Stock (" + stock + ")";
        return "In Stock (" + stock + ")";
    }

    public boolean reduceStock(int qty) {
        if (qty <= 0 || qty > stock) {
            return false;
        }
        stock -= qty;
        return true;
    }

    public void restoreStock(int qty) {
        if (qty > 0) {
            stock += qty;
        }
    }

    // ---- Getters & Setters ----
    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = PricingUtil.money(price);
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent != null ? discountPercent : BigDecimal.ZERO;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String getEntityType() {
        return "Product";
    }

    @Override
    public String getDisplayTitle() {
        return name + " (" + getCode() + ")";
    }

    @Override
    public String getSummary() {
        return String.format("%s | %s | %s | %s | Stock: %d",
            getCode(), name, categoryName != null ? categoryName : "-",
            PricingUtil.formatCurrency(getDiscountedPrice()), stock);
    }

    @Override
    public String toString() {
        return getDisplayTitle();
    }
}
