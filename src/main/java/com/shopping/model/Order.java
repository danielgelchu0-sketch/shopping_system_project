package com.shopping.model;

import com.shopping.util.PricingUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer order entity mapped to the orders table with full pricing breakdown.
 */
public class Order extends Entity {

    private int userId;
    private String customerCode;
    private String customerName;
    private String customerEmail;
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal discountTotal = BigDecimal.ZERO;
    private BigDecimal taxAmount = BigDecimal.ZERO;
    private BigDecimal deliveryFee = BigDecimal.ZERO;
    private BigDecimal totalCost = BigDecimal.ZERO;
    private OrderStatus status = OrderStatus.PENDING;
    private String shippingAddress;
    private LocalDateTime orderDate;
    private LocalDateTime updatedAt;
    private List<OrderItem> items = new ArrayList<>();
    private Payment payment;

    public Order() {
    }

    public Order(int id, String code, int userId, String customerCode, String customerName,
                 String customerEmail, BigDecimal subtotal, BigDecimal discountTotal,
                 BigDecimal taxAmount, BigDecimal deliveryFee, BigDecimal totalCost,
                 OrderStatus status, String shippingAddress, LocalDateTime orderDate) {
        super(id, code);
        this.userId = userId;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.subtotal = PricingUtil.money(subtotal);
        this.discountTotal = PricingUtil.money(discountTotal);
        this.taxAmount = PricingUtil.money(taxAmount);
        this.deliveryFee = PricingUtil.money(deliveryFee);
        this.totalCost = PricingUtil.money(totalCost);
        this.status = status != null ? status : OrderStatus.PENDING;
        this.shippingAddress = shippingAddress;
        this.orderDate = orderDate;
    }

    // ---- Getters & Setters ----
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = PricingUtil.money(subtotal);
    }

    public BigDecimal getDiscountTotal() {
        return discountTotal;
    }

    public void setDiscountTotal(BigDecimal discountTotal) {
        this.discountTotal = PricingUtil.money(discountTotal);
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = PricingUtil.money(taxAmount);
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(BigDecimal deliveryFee) {
        this.deliveryFee = PricingUtil.money(deliveryFee);
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = PricingUtil.money(totalCost);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    @Override
    public String getEntityType() {
        return "Order";
    }

    @Override
    public String getDisplayTitle() {
        return "Order " + getCode() + " (" + status.getDisplayName() + ")";
    }

    @Override
    public String getSummary() {
        return String.format("%s | %s | %s | %s | %d item(s)",
            getCode(), customerName != null ? customerName : "-",
            status.getDisplayName(), PricingUtil.formatCurrency(totalCost), items.size());
    }
}
