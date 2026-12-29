package com.shopping.dao.impl;

import com.shopping.config.DatabaseConfig;
import com.shopping.dao.DataAccessException;
import com.shopping.dao.OrderDao;
import com.shopping.model.Order;
import com.shopping.model.OrderItem;
import com.shopping.model.OrderSort;
import com.shopping.model.OrderStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcOrderDao implements OrderDao {

    private static final String BASE_SELECT =
        "SELECT o.id, o.order_code, o.user_id, u.user_code AS customer_code, "
            + "u.full_name AS customer_name, u.email AS customer_email, "
            + "o.subtotal, o.discount_total, o.tax_amount, o.delivery_fee, o.total_cost, "
            + "o.status, o.shipping_address, o.order_date, o.updated_at "
            + "FROM orders o "
            + "JOIN users u ON o.user_id = u.id";

    @Override
    public Optional<Order> findById(int id) {
        String sql = BASE_SELECT + " WHERE o.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Order order = mapOrder(rs);
                order.setItems(findItemsByOrderId(conn, order.getId()));
                return Optional.of(order);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find order: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Order> findByCode(String code) {
        String sql = BASE_SELECT + " WHERE LOWER(o.order_code) = LOWER(?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Order order = mapOrder(rs);
                order.setItems(findItemsByOrderId(conn, order.getId()));
                return Optional.of(order);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find order by code: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Order> findByUserId(int userId) {
        String sql = BASE_SELECT + " WHERE o.user_id = ? ORDER BY o.order_date DESC, o.id DESC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrder(rs);
                    order.setItems(findItemsByOrderId(conn, order.getId()));
                    orders.add(order);
                }
            }
            return orders;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load order history: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Order> findAll() {
        return search(null, null, OrderSort.DATE_DESC);
    }

    @Override
    public List<Order> search(String keyword, OrderStatus statusFilter, OrderSort sortBy) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(o.order_code) LIKE ? OR LOWER(u.full_name) LIKE ? "
                + "OR LOWER(u.email) LIKE ? OR LOWER(u.user_code) LIKE ?)");
            String like = "%" + keyword.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (statusFilter != null) {
            sql.append(" AND o.status = ?");
            params.add(statusFilter.name());
        }

        OrderSort safeSort = sortBy != null ? sortBy : OrderSort.DATE_DESC;
        sql.append(" ORDER BY ").append(safeSort.getSqlOrderBy());

        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrder(rs);
                    order.setItems(findItemsByOrderId(conn, order.getId()));
                    orders.add(order);
                }
            }
            return orders;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search orders: " + e.getMessage(), e);
        }
    }

    @Override
    public List<OrderItem> findItemsByOrderId(int orderId) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return findItemsByOrderId(conn, orderId);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load order items: " + e.getMessage(), e);
        }
    }

    private List<OrderItem> findItemsByOrderId(Connection conn, int orderId) throws SQLException {
        String sql = "SELECT oi.id, oi.order_id, oi.product_id, p.product_code, "
            + "oi.product_name_snapshot, oi.unit_price_snapshot, oi.discount_snapshot, "
            + "oi.quantity, oi.line_total "
            + "FROM order_items oi "
            + "JOIN products p ON oi.product_id = p.id "
            + "WHERE oi.order_id = ? ORDER BY oi.id ASC";
        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(
                        rs.getInt("id"),
                        rs.getInt("order_id"),
                        rs.getInt("product_id"),
                        rs.getString("product_code"),
                        rs.getString("product_name_snapshot"),
                        rs.getBigDecimal("unit_price_snapshot"),
                        rs.getBigDecimal("discount_snapshot"),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("line_total")
                    ));
                }
            }
        }
        return items;
    }

    @Override
    public String nextOrderCode() {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return nextOrderCode(conn);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to generate order code: " + e.getMessage(), e);
        }
    }

    @Override
    public String nextOrderCode(Connection conn) {
        try {
            return JdbcHelper.nextCode(conn, "orders", "order_code", "O", 3);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to generate order code: " + e.getMessage(), e);
        }
    }

    @Override
    public Order insertOrder(Connection conn, Order order) {
        String sql = "INSERT INTO orders "
            + "(order_code, user_id, subtotal, discount_total, tax_amount, delivery_fee, "
            + "total_cost, status, shipping_address) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (order.getCode() == null || order.getCode().isBlank()) {
                order.setCode(JdbcHelper.nextCode(conn, "orders", "order_code", "O", 3));
            }
            ps.setString(1, order.getCode());
            ps.setInt(2, order.getUserId());
            ps.setBigDecimal(3, order.getSubtotal());
            ps.setBigDecimal(4, order.getDiscountTotal());
            ps.setBigDecimal(5, order.getTaxAmount());
            ps.setBigDecimal(6, order.getDeliveryFee());
            ps.setBigDecimal(7, order.getTotalCost());
            ps.setString(8, order.getStatus().name());
            ps.setString(9, order.getShippingAddress());
            ps.executeUpdate();
            order.setId(JdbcHelper.extractGeneratedKey(ps, "order"));
            return order;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert order: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertOrderItems(Connection conn, int orderId, List<OrderItem> items) {
        String sql = "INSERT INTO order_items "
            + "(order_id, product_id, product_name_snapshot, unit_price_snapshot, "
            + "discount_snapshot, quantity, line_total) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setInt(1, orderId);
                ps.setInt(2, item.getProductId());
                ps.setString(3, item.getProductNameSnapshot());
                ps.setBigDecimal(4, item.getUnitPriceSnapshot());
                ps.setBigDecimal(5, item.getDiscountSnapshot());
                ps.setInt(6, item.getQuantity());
                ps.setBigDecimal(7, item.getLineTotal());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert order items: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateStatus(int orderId, OrderStatus status) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            updateStatus(conn, orderId, status);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update order status: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateStatus(Connection conn, int orderId, OrderStatus status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update order status: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(int orderId) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete order: " + e.getMessage(), e);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count orders: " + e.getMessage(), e);
        }
    }

    @Override
    public int countByStatus(OrderStatus status) {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count orders by status: " + e.getMessage(), e);
        }
    }

    @Override
    public BigDecimal sumRevenue() {
        String sql = "SELECT COALESCE(SUM(total_cost), 0) FROM orders WHERE status <> 'CANCELLED'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to calculate revenue: " + e.getMessage(), e);
        }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order(
            rs.getInt("id"),
            rs.getString("order_code"),
            rs.getInt("user_id"),
            rs.getString("customer_code"),
            rs.getString("customer_name"),
            rs.getString("customer_email"),
            rs.getBigDecimal("subtotal"),
            rs.getBigDecimal("discount_total"),
            rs.getBigDecimal("tax_amount"),
            rs.getBigDecimal("delivery_fee"),
            rs.getBigDecimal("total_cost"),
            OrderStatus.fromDb(rs.getString("status")),
            rs.getString("shipping_address"),
            JdbcHelper.toLocalDateTime(rs.getTimestamp("order_date"))
        );
        order.setUpdatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("updated_at")));
        return order;
    }
}
