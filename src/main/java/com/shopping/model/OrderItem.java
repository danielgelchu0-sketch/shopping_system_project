package com.shopping.model;

import com.shopping.util.PricingUtil;

import java.math.BigDecimal;

/**
 * Snapshot line item persisted inside order_items.
 * Preserves product name, unit price, and discount at purchase time.
 */
public class OrderItem {

    private int id;
    private int orderId;
    private int productId;
    private String productCode;
    private String productNameSnapshot;
    private BigDecimal unitPriceSnapshot = BigDecimal.ZERO;
    private BigDecimal discountSnapshot = BigDecimal.ZERO;
    private int quantity;
    private BigDecimal lineTotal = BigDecimal.ZERO;

    public OrderItem() {
    }

    public OrderItem(int id, int orderId, int productId, String productCode,
                     String productNameSnapshot, BigDecimal unitPriceSnapshot,
                     BigDecimal discountSnapshot, int quantity, BigDecimal lineTotal) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.productCode = productCode;
        this.productNameSnapshot = productNameSnapshot;
        this.unitPriceSnapshot = PricingUtil.money(unitPriceSnapshot);
        this.discountSnapshot = discountSnapshot != null ? discountSnapshot : BigDecimal.ZERO;
        this.quantity = quantity;
        this.lineTotal = PricingUtil.money(lineTotal);
    }

    public static OrderItem fromCartItem(CartItem ci) {
        return new OrderItem(
            0, 0, ci.getProductId(), ci.getProductCode(), ci.getProductName(),
            ci.getUnitPrice(), ci.getDiscountPercent(), ci.getQuantity(), ci.getLineTotal()
        );
    }

    // ---- Getters & Setters ----
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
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

    public String getProductNameSnapshot() {
        return productNameSnapshot;
    }

    public void setProductNameSnapshot(String productNameSnapshot) {
        this.productNameSnapshot = productNameSnapshot;
    }

    public BigDecimal getUnitPriceSnapshot() {
        return unitPriceSnapshot;
    }

    public void setUnitPriceSnapshot(BigDecimal unitPriceSnapshot) {
        this.unitPriceSnapshot = PricingUtil.money(unitPriceSnapshot);
    }

    public BigDecimal getDiscountSnapshot() {
        return discountSnapshot;
    }

    public void setDiscountSnapshot(BigDecimal discountSnapshot) {
        this.discountSnapshot = discountSnapshot != null ? discountSnapshot : BigDecimal.ZERO;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = PricingUtil.money(lineTotal);
    }
}
