package com.shopping.dao.impl;

import com.shopping.config.DatabaseConfig;
import com.shopping.dao.DataAccessException;
import com.shopping.dao.PaymentDao;
import com.shopping.model.Payment;
import com.shopping.model.PaymentMethod;
import com.shopping.model.PaymentStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcPaymentDao implements PaymentDao {

    private static final String BASE_SELECT =
        "SELECT p.id, p.payment_code, p.order_id, o.order_code, p.user_id, "
            + "u.full_name AS customer_name, p.amount, p.method, p.status, "
            + "p.reference_code, p.paid_at, p.created_at "
            + "FROM payments p "
            + "JOIN orders o ON p.order_id = o.id "
            + "JOIN users u ON p.user_id = u.id";

    @Override
    public Optional<Payment> findById(int id) {
        String sql = BASE_SELECT + " WHERE p.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapPayment(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find payment: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Payment> findByOrderId(int orderId) {
        String sql = BASE_SELECT + " WHERE p.order_id = ? ORDER BY p.id DESC LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapPayment(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find payment for order: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Payment> findByUserId(int userId) {
        String sql = BASE_SELECT + " WHERE p.user_id = ? ORDER BY p.created_at DESC, p.id DESC";
        List<Payment> payments = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapPayment(rs));
                }
            }
            return payments;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load payment history: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Payment> findAll() {
        String sql = BASE_SELECT + " ORDER BY p.created_at DESC, p.id DESC";
        List<Payment> payments = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                payments.add(mapPayment(rs));
            }
            return payments;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load payments: " + e.getMessage(), e);
        }
    }

    @Override
    public String nextPaymentCode() {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return nextPaymentCode(conn);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to generate payment code: " + e.getMessage(), e);
        }
    }

    @Override
    public String nextPaymentCode(Connection conn) {
        try {
            return JdbcHelper.nextCode(conn, "payments", "payment_code", "PAY", 3);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to generate payment code: " + e.getMessage(), e);
        }
    }

    @Override
    public Payment insert(Connection conn, Payment payment) {
        String sql = "INSERT INTO payments "
            + "(payment_code, order_id, user_id, amount, method, status, reference_code, paid_at) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (payment.getCode() == null || payment.getCode().isBlank()) {
                payment.setCode(JdbcHelper.nextCode(conn, "payments", "payment_code", "PAY", 3));
            }
            ps.setString(1, payment.getCode());
            ps.setInt(2, payment.getOrderId());
            ps.setInt(3, payment.getUserId());
            ps.setBigDecimal(4, payment.getAmount());
            ps.setString(5, payment.getMethod().name());
            ps.setString(6, payment.getStatus().name());
            ps.setString(7, payment.getReferenceCode());
            ps.setTimestamp(8, JdbcHelper.toTimestamp(payment.getPaidAt()));
            ps.executeUpdate();
            payment.setId(JdbcHelper.extractGeneratedKey(ps, "payment"));
            return payment;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to record payment: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateStatus(int paymentId, PaymentStatus status, String referenceCode, LocalDateTime paidAt) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            updateStatus(conn, paymentId, status, referenceCode, paidAt);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update payment status: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateStatus(Connection conn, int paymentId, PaymentStatus status,
                             String referenceCode, LocalDateTime paidAt) {
        String sql = "UPDATE payments SET status = ?, reference_code = ?, paid_at = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, referenceCode);
            ps.setTimestamp(3, JdbcHelper.toTimestamp(paidAt));
            ps.setInt(4, paymentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update payment status: " + e.getMessage(), e);
        }
    }

    private Payment mapPayment(ResultSet rs) throws SQLException {
        return new Payment(
            rs.getInt("id"),
            rs.getString("payment_code"),
            rs.getInt("order_id"),
            rs.getString("order_code"),
            rs.getInt("user_id"),
            rs.getString("customer_name"),
            rs.getBigDecimal("amount"),
            PaymentMethod.fromDb(rs.getString("method")),
            PaymentStatus.fromDb(rs.getString("status")),
            rs.getString("reference_code"),
            JdbcHelper.toLocalDateTime(rs.getTimestamp("paid_at")),
            JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at"))
        );
    }
}
