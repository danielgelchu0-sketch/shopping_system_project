package com.shopping.model;

import com.shopping.util.PricingUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Persistent shopping cart line item joined with live product details.
 */
public class CartItem {

    private int id;
    private int userId;
    private int productId;
    private String productCode;
    private String productName;
    private String categoryName;
    private BigDecimal unitPrice = BigDecimal.ZERO;
    private BigDecimal discountPercent = BigDecimal.ZERO;
    private int availableStock;
    private String imagePath;
    private int quantity;
    private LocalDateTime addedAt;

    public CartItem() {
    }

    public CartItem(int id, int userId, int productId, String productCode, String productName,
                    String categoryName, BigDecimal unitPrice, BigDecimal discountPercent,
                    int availableStock, String imagePath, int quantity) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.productCode = productCode;
        this.productName = productName;
        this.categoryName = categoryName;
        this.unitPrice = PricingUtil.money(unitPrice);
        this.discountPercent = discountPercent != null ? discountPercent : BigDecimal.ZERO;
        this.availableStock = availableStock;
        this.imagePath = imagePath;
        this.quantity = quantity;
    }

    public BigDecimal getDiscountedUnitPrice() {
        return PricingUtil.discountedUnitPrice(unitPrice, discountPercent);
    }

    public BigDecimal getGrossTotal() {
        return PricingUtil.lineGross(unitPrice, quantity);
    }

    public BigDecimal getDiscountAmount() {
        return PricingUtil.lineDiscount(unitPrice, discountPercent, quantity);
    }

    public BigDecimal getLineTotal() {
        return PricingUtil.lineTotal(unitPrice, discountPercent, quantity);
    }

    public PricingUtil.PricedLine toPricedLine() {
        return new PricingUtil.PricedLine(unitPrice, discountPercent, quantity);
    }

    // ---- Getters & Setters ----
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = PricingUtil.money(unitPrice);
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent != null ? discountPercent : BigDecimal.ZERO;
    }

    public int getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(int availableStock) {
        this.availableStock = availableStock;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }
}
