package com.shopping.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DomainModelTest {

    @Test
    void adminAndCustomerHavePolymorphicRbacPermissions() {
        User admin = new Admin(1, "A001", "Admin User", "admin@shop.et", "0911000001",
            "Haramaya", "hash", "Q?", "ans", true);
        User customer = new Customer(2, "C001", "John Doe", "john@example.com", "0912345678",
            "Addis Ababa", "hash", "Q?", "ans", true);

        assertEquals(Role.ADMIN, admin.getRole());
        assertTrue(admin.canManageCatalog());
        assertTrue(admin.canManageAllOrders());
        assertTrue(admin.canManageUsers());
        assertTrue(admin.canViewReports());

        assertEquals(Role.CUSTOMER, customer.getRole());
        assertFalse(customer.canManageCatalog());
        assertFalse(customer.canManageAllOrders());
        assertFalse(customer.canManageUsers());
        assertFalse(customer.canViewReports());

        assertNotEquals(admin, customer);
    }

    @Test
    void productDiscountAndStockHelpersWork() {
        Product p = new Product(1, "P001", 1, "Electronics", "Laptop Pro 15",
            "Fast laptop", new BigDecimal("1000.00"), new BigDecimal("15.00"), 4, null, true);

        assertEquals(new BigDecimal("850.00"), p.getDiscountedPrice());
        assertTrue(p.isInStock());
        assertTrue(p.isLowStock());
        assertEquals("Low Stock (4)", p.getAvailabilityLabel());

        assertFalse(p.reduceStock(5));
        assertEquals(4, p.getStock());

        assertTrue(p.reduceStock(4));
        assertEquals(0, p.getStock());
        assertFalse(p.isInStock());
        assertEquals("Out of Stock", p.getAvailabilityLabel());

        p.restoreStock(2);
        assertEquals(2, p.getStock());
    }

    @Test
    void cartItemAndOrderItemSnapshotMathMatches() {
        CartItem ci = new CartItem(1, 2, 1, "P001", "Laptop Pro 15", "Electronics",
            new BigDecimal("2000.00"), new BigDecimal("10.00"), 10, null, 3);

        assertEquals(new BigDecimal("6000.00"), ci.getGrossTotal());
        assertEquals(new BigDecimal("600.00"), ci.getDiscountAmount());
        assertEquals(new BigDecimal("5400.00"), ci.getLineTotal());

        OrderItem snapshot = OrderItem.fromCartItem(ci);
        assertEquals("Laptop Pro 15", snapshot.getProductNameSnapshot());
        assertEquals(new BigDecimal("2000.00"), snapshot.getUnitPriceSnapshot());
        assertEquals(new BigDecimal("10.00"), snapshot.getDiscountSnapshot());
        assertEquals(3, snapshot.getQuantity());
        assertEquals(new BigDecimal("5400.00"), snapshot.getLineTotal());
    }

    @Test
    void orderStatusAndPaymentMethodRulesWork() {
        assertTrue(OrderStatus.PENDING.canCustomerCancel());
        assertTrue(OrderStatus.CONFIRMED.canCustomerCancel());
        assertFalse(OrderStatus.SHIPPED.canCustomerCancel());
        assertFalse(OrderStatus.DELIVERED.canCustomerCancel());
        assertFalse(OrderStatus.CANCELLED.canCustomerCancel());

        assertTrue(OrderStatus.CONFIRMED.holdsStock());
        assertFalse(OrderStatus.CANCELLED.holdsStock());

        assertEquals(PaymentStatus.PENDING, PaymentMethod.CASH_ON_DELIVERY.defaultCheckoutStatus());
        assertEquals(PaymentStatus.PAID, PaymentMethod.TELEBIRR.defaultCheckoutStatus());
        assertEquals(PaymentStatus.PAID, PaymentMethod.BANK_TRANSFER.defaultCheckoutStatus());
        assertEquals(PaymentStatus.PAID, PaymentMethod.CARD.defaultCheckoutStatus());
    }

    @Test
    void sortEnumsExposeSafeSqlClauses() {
        for (ProductSort sort : ProductSort.values()) {
            assertNotNull(sort.getSqlOrderBy());
            assertFalse(sort.getSqlOrderBy().contains(";"));
        }
        for (OrderSort sort : OrderSort.values()) {
            assertNotNull(sort.getSqlOrderBy());
            assertFalse(sort.getSqlOrderBy().contains(";"));
        }
    }

    @Test
    void entityEqualityUsesIdWhenPersisted() {
        Product p1 = new Product(10, "P010", 1, "Cat", "A", "", BigDecimal.TEN, BigDecimal.ZERO, 1, null, true);
        Product p2 = new Product(10, "P010", 1, "Cat", "A renamed", "", BigDecimal.TEN, BigDecimal.ZERO, 2, null, true);
        Product p3 = new Product(11, "P011", 1, "Cat", "B", "", BigDecimal.TEN, BigDecimal.ZERO, 1, null, true);

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);
    }
}
