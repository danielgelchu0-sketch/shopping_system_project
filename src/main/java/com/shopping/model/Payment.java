package com.shopping.model;

import com.shopping.util.PricingUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment record entity mapped to the payments table.
 */
public class Payment extends Entity {

    private int orderId;
    private String orderCode;
    private int userId;
    private String customerName;
    private BigDecimal amount = BigDecimal.ZERO;
    private PaymentMethod method = PaymentMethod.CASH_ON_DELIVERY;
    private PaymentStatus status = PaymentStatus.PENDING;
    private String referenceCode;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;

    public Payment() {
    }

    public Payment(int id, String code, int orderId, String orderCode, int userId,
                   String customerName, BigDecimal amount, PaymentMethod method,
                   PaymentStatus status, String referenceCode, LocalDateTime paidAt,
                   LocalDateTime createdAt) {
        super(id, code);
        this.orderId = orderId;
        this.orderCode = orderCode;
        this.userId = userId;
        this.customerName = customerName;
        this.amount = PricingUtil.money(amount);
        this.method = method != null ? method : PaymentMethod.CASH_ON_DELIVERY;
        this.status = status != null ? status : PaymentStatus.PENDING;
        this.referenceCode = referenceCode;
        this.paidAt = paidAt;
        this.createdAt = createdAt;
    }

    // ---- Getters & Setters ----
    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = PricingUtil.money(amount);
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public void setReferenceCode(String referenceCode) {
        this.referenceCode = referenceCode;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String getEntityType() {
        return "Payment";
    }

    @Override
    public String getDisplayTitle() {
        return "Payment " + getCode() + " (" + status.getDisplayName() + ")";
    }

    @Override
    public String getSummary() {
        return String.format("%s | Order %s | %s | %s | %s",
            getCode(), orderCode != null ? orderCode : "-",
            method.getDisplayName(), status.getDisplayName(),
            PricingUtil.formatCurrency(amount));
    }
}
