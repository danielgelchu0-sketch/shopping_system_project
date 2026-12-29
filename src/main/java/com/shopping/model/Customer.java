package com.shopping.model;

/**
 * Customer user account with storefront, cart, order history, and profile permissions.
 */
public class Customer extends User {

    public Customer() {
    }

    public Customer(int id, String code, String fullName, String email, String phone,
                    String address, String passwordHash, String securityQuestion,
                    String securityAnswerHash, boolean active) {
        super(id, code, fullName, email, phone, address, passwordHash,
            securityQuestion, securityAnswerHash, active);
    }

    @Override
    public Role getRole() {
        return Role.CUSTOMER;
    }

    @Override
    public String getEntityType() {
        return "Customer";
    }

    @Override
    public boolean canManageCatalog() {
        return false;
    }

    @Override
    public boolean canManageAllOrders() {
        return false;
    }

    @Override
    public boolean canManageUsers() {
        return false;
    }

    @Override
    public boolean canViewReports() {
        return false;
    }
}
