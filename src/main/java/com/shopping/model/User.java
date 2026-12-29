package com.shopping.model;

import java.time.LocalDateTime;

/**
 * Abstract user account base class shared by Admin and Customer.
 * Demonstrates: INHERITANCE, ABSTRACTION, ENCAPSULATION, and RBAC POLYMORPHISM.
 */
public abstract class User extends Entity {

    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String passwordHash;
    private String securityQuestion;
    private String securityAnswerHash;
    private boolean active = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected User() {
    }

    protected User(int id, String code, String fullName, String email, String phone,
                   String address, String passwordHash, String securityQuestion,
                   String securityAnswerHash, boolean active) {
        super(id, code);
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.passwordHash = passwordHash;
        this.securityQuestion = securityQuestion;
        this.securityAnswerHash = securityAnswerHash;
        this.active = active;
    }

    // ---- Role & RBAC permissions (Polymorphism) ----
    public abstract Role getRole();

    public abstract boolean canManageCatalog();

    public abstract boolean canManageAllOrders();

    public abstract boolean canManageUsers();

    public abstract boolean canViewReports();

    // ---- Getters & Setters ----
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }

    public String getSecurityAnswerHash() {
        return securityAnswerHash;
    }

    public void setSecurityAnswerHash(String securityAnswerHash) {
        this.securityAnswerHash = securityAnswerHash;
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
    public String getDisplayTitle() {
        return fullName + " (" + getCode() + ")";
    }

    @Override
    public String getSummary() {
        return String.format("%s | %s | %s | %s | %s",
            getCode(), getRole().getDisplayName(), fullName, email, phone);
    }

    @Override
    public String toString() {
        return getDisplayTitle();
    }
}
