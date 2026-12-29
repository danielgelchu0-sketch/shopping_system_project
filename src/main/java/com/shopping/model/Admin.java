package com.shopping.model;

/**
 * Administrator user account with full catalog, customer, order, and reporting permissions.
 */
public class Admin extends User {

    public Admin() {
    }

    public Admin(int id, String code, String fullName, String email, String phone,
                 String address, String passwordHash, String securityQuestion,
                 String securityAnswerHash, boolean active) {
        super(id, code, fullName, email, phone, address, passwordHash,
            securityQuestion, securityAnswerHash, active);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public String getEntityType() {
        return "Admin";
    }

    @Override
    public boolean canManageCatalog() {
        return true;
    }

    @Override
    public boolean canManageAllOrders() {
        return true;
    }

    @Override
    public boolean canManageUsers() {
        return true;
    }

    @Override
    public boolean canViewReports() {
        return true;
    }
}
