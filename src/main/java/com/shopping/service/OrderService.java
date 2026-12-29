package com.shopping.service;

import com.shopping.config.DatabaseConfig;
import com.shopping.dao.CartDao;
import com.shopping.dao.DataAccessException;
import com.shopping.dao.OrderDao;
import com.shopping.dao.PaymentDao;
import com.shopping.dao.ProductDao;
import com.shopping.model.CartItem;
import com.shopping.model.Order;
import com.shopping.model.OrderItem;
import com.shopping.model.OrderSort;
import com.shopping.model.OrderStatus;
import com.shopping.model.Payment;
import com.shopping.model.PaymentMethod;
import com.shopping.model.PaymentStatus;
import com.shopping.model.User;
import com.shopping.util.PricingUtil;
import com.shopping.util.SessionContext;
import com.shopping.util.ValidationUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrates order checkout, cancellation, status updates, and payment tracking
 * using atomic JDBC transactions (commit / rollback) to guarantee stock consistency.
 */
public class OrderService {

    private final OrderDao orderDao;
    private final CartDao cartDao;
    private final ProductDao productDao;
    private final PaymentDao paymentDao;

    public OrderService(OrderDao orderDao, CartDao cartDao, ProductDao productDao, PaymentDao paymentDao) {
        this.orderDao = orderDao;
        this.cartDao = cartDao;
        this.productDao = productDao;
        this.paymentDao = paymentDao;
    }

    /**
     * Places an order atomically:
     * 1. Validates cart & payment info
     * 2. Decrements product stock (aborts & rolls back if any item lacks stock)
     * 3. Inserts order + order_items snapshots
     * 4. Records payment row
     * 5. Clears customer cart
     */
    public Order placeOrder(int userId, String shippingAddress,
                            PaymentMethod paymentMethod, String paymentReference) {
        return placeOrder(userId, shippingAddress, paymentMethod, paymentReference, null);
    }

    public Order placeOrder(int userId, String shippingAddress, PaymentMethod paymentMethod,
                            String paymentReference, java.util.Set<Integer> onlyProductIds) {
        User actor = SessionContext.requireUser();
        if (actor.getId() != userId && !actor.canManageAllOrders()) {
            throw new ServiceException("Access denied.");
        }
        if (!ValidationUtil.isNotBlank(shippingAddress)) {
            throw new ServiceException("Shipping address is required.");
        }
        if (paymentMethod == null) {
            throw new ServiceException("Please select a payment method.");
        }
        if (paymentMethod != PaymentMethod.CASH_ON_DELIVERY && !ValidationUtil.isNotBlank(paymentReference)) {
            throw new ServiceException("Please enter a payment transaction/reference code for "
                + paymentMethod.getDisplayName() + ".");
        }

        List<CartItem> cartItems = cartDao.findByUserId(userId).stream()
            .filter(ci -> onlyProductIds == null || onlyProductIds.contains(ci.getProductId()))
            .toList();
        if (cartItems.isEmpty()) {
            throw new ServiceException("Your shopping cart is empty. Add products before checking out.");
        }

        List<PricingUtil.PricedLine> pricedLines = cartItems.stream()
            .map(CartItem::toPricedLine)
            .toList();
        PricingUtil.OrderTotals totals = PricingUtil.calculateOrderTotals(pricedLines);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem ci : cartItems) {
            orderItems.add(OrderItem.fromCartItem(ci));
        }

        OrderStatus initialOrderStatus = paymentMethod == PaymentMethod.CASH_ON_DELIVERY
            ? OrderStatus.PENDING
            : OrderStatus.CONFIRMED;
        PaymentStatus initialPaymentStatus = paymentMethod.defaultCheckoutStatus();
        LocalDateTime paidAt = initialPaymentStatus == PaymentStatus.PAID ? LocalDateTime.now() : null;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Atomic stock deduction (prevents overselling)
                for (CartItem ci : cartItems) {
                    boolean decremented = productDao.decrementStockIfAvailable(conn, ci.getProductId(), ci.getQuantity());
                    if (!decremented) {
                        throw new ServiceException("Insufficient stock for '" + ci.getProductName()
                            + "'. Please adjust your cart quantity and try again.");
                    }
                }

                // 2. Insert order header
                String orderCode = orderDao.nextOrderCode(conn);
                Order order = new Order(
                    0, orderCode, userId, actor.getCode(), actor.getFullName(), actor.getEmail(),
                    totals.subtotal(), totals.discountTotal(), totals.taxAmount(),
                    totals.deliveryFee(), totals.totalCost(),
                    initialOrderStatus, shippingAddress.trim(), LocalDateTime.now()
                );
                orderDao.insertOrder(conn, order);

                // 3. Insert order item snapshots
                orderDao.insertOrderItems(conn, order.getId(), orderItems);
                order.setItems(orderItems);

                // 4. Record payment
                String finalRef = ValidationUtil.isNotBlank(paymentReference)
                    ? paymentReference.trim()
                    : "COD-" + orderCode;
                Payment payment = new Payment(
                    0, paymentDao.nextPaymentCode(conn), order.getId(), orderCode,
                    userId, actor.getFullName(), totals.totalCost(),
                    paymentMethod, initialPaymentStatus, finalRef, paidAt, LocalDateTime.now()
                );
                paymentDao.insert(conn, payment);
                order.setPayment(payment);

                // 5. Clear cart
                try (java.sql.PreparedStatement del = conn.prepareStatement(
                        "DELETE FROM cart_items WHERE user_id = ? AND product_id = ?")) {
                    for (CartItem ci : cartItems) {
                        del.setInt(1, userId);
                        del.setInt(2, ci.getProductId());
                        del.executeUpdate();
                    }
                }

                conn.commit();
                return order;
            } catch (RuntimeException | SQLException ex) {
                conn.rollback();
                if (ex instanceof ServiceException se) {
                    throw se;
                }
                throw new DataAccessException("Checkout failed and was rolled back: " + ex.getMessage(), ex);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not complete checkout transaction: " + e.getMessage(), e);
        }
    }

    /**
     * Cancels an order atomically, restoring product stock and updating payment status.
     */
    public Order cancelOrder(int orderId) {
        User actor = SessionContext.requireUser();
        Order order = getOrderWithDetails(orderId);

        boolean isOwner = order.getUserId() == actor.getId();
        if (!isOwner && !actor.canManageAllOrders()) {
            throw new ServiceException("You do not have permission to cancel this order.");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ServiceException("This order is already cancelled.");
        }
        if (!actor.canManageAllOrders() && !order.getStatus().canCustomerCancel()) {
            throw new ServiceException("Orders that are already " + order.getStatus().getDisplayName()
                + " cannot be cancelled.");
        }
        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new ServiceException("Delivered orders cannot be cancelled.");
        }

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (OrderItem item : order.getItems()) {
                    productDao.restoreStock(conn, item.getProductId(), item.getQuantity());
                }
                orderDao.updateStatus(conn, orderId, OrderStatus.CANCELLED);
                order.setStatus(OrderStatus.CANCELLED);

                Payment payment = order.getPayment();
                if (payment != null) {
                    PaymentStatus newPayStatus = payment.getStatus() == PaymentStatus.PAID
                        ? PaymentStatus.REFUNDED
                        : PaymentStatus.FAILED;
                    paymentDao.updateStatus(conn, payment.getId(), newPayStatus,
                        payment.getReferenceCode(), payment.getPaidAt());
                    payment.setStatus(newPayStatus);
                }

                conn.commit();
                return order;
            } catch (RuntimeException | SQLException ex) {
                conn.rollback();
                throw new DataAccessException("Cancellation failed and was rolled back: " + ex.getMessage(), ex);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not cancel order: " + e.getMessage(), e);
        }
    }

    public Order updateOrderStatus(int orderId, OrderStatus newStatus) {
        SessionContext.requireAdmin();
        if (newStatus == null) {
            throw new ServiceException("Please select a valid order status.");
        }
        if (newStatus == OrderStatus.CANCELLED) {
            return cancelOrder(orderId);
        }

        Order order = getOrderWithDetails(orderId);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ServiceException("Cannot reopen a cancelled order.");
        }

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                orderDao.updateStatus(conn, orderId, newStatus);
                order.setStatus(newStatus);

                // Auto-mark Cash on Delivery as PAID once delivered
                Payment payment = order.getPayment();
                if (newStatus == OrderStatus.DELIVERED && payment != null
                    && payment.getStatus() == PaymentStatus.PENDING) {
                    LocalDateTime now = LocalDateTime.now();
                    paymentDao.updateStatus(conn, payment.getId(), PaymentStatus.PAID,
                        payment.getReferenceCode(), now);
                    payment.setStatus(PaymentStatus.PAID);
                    payment.setPaidAt(now);
                }
                conn.commit();
                return order;
            } catch (RuntimeException | SQLException ex) {
                conn.rollback();
                throw new DataAccessException("Failed to update order status: " + ex.getMessage(), ex);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not update order status: " + e.getMessage(), e);
        }
    }

    public void updatePaymentStatus(int paymentId, PaymentStatus newStatus, String referenceCode) {
        SessionContext.requireAdmin();
        Payment payment = paymentDao.findById(paymentId)
            .orElseThrow(() -> new ServiceException("Payment record not found."));
        LocalDateTime paidAt = newStatus == PaymentStatus.PAID
            ? (payment.getPaidAt() != null ? payment.getPaidAt() : LocalDateTime.now())
            : payment.getPaidAt();
        paymentDao.updateStatus(paymentId, newStatus, referenceCode, paidAt);
    }

    public void deleteOrder(int orderId, boolean restoreStockIfActive) {
        SessionContext.requireAdmin();
        Order order = getOrderWithDetails(orderId);
        if (restoreStockIfActive && order.getStatus().holdsStock()) {
            try (Connection conn = DatabaseConfig.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    for (OrderItem item : order.getItems()) {
                        productDao.restoreStock(conn, item.getProductId(), item.getQuantity());
                    }
                    conn.commit();
                } catch (RuntimeException | SQLException ex) {
                    conn.rollback();
                    throw new DataAccessException("Failed to restore stock before deleting order: " + ex.getMessage(), ex);
                }
            } catch (SQLException e) {
                throw new DataAccessException("Could not restore stock: " + e.getMessage(), e);
            }
        }
        orderDao.deleteById(orderId);
    }

    public Order getOrderWithDetails(int orderId) {
        Order order = orderDao.findById(orderId)
            .orElseThrow(() -> new ServiceException("Order not found."));
        paymentDao.findByOrderId(orderId).ifPresent(order::setPayment);
        return order;
    }

    public List<Order> getOrderHistory(int userId) {
        List<Order> orders = orderDao.findByUserId(userId);
        for (Order o : orders) {
            paymentDao.findByOrderId(o.getId()).ifPresent(o::setPayment);
        }
        return orders;
    }

    public List<Order> searchOrders(String keyword, OrderStatus statusFilter, OrderSort sortBy) {
        SessionContext.requireAdmin();
        List<Order> orders = orderDao.search(keyword, statusFilter, sortBy);
        for (Order o : orders) {
            paymentDao.findByOrderId(o.getId()).ifPresent(o::setPayment);
        }
        return orders;
    }

    public List<Payment> getPaymentHistory(int userId) {
        return paymentDao.findByUserId(userId);
    }

    public List<Payment> getAllPayments() {
        SessionContext.requireAdmin();
        return paymentDao.findAll();
    }
}
