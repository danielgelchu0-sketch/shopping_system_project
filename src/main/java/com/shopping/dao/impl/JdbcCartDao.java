package com.shopping.dao.impl;

import com.shopping.config.DatabaseConfig;
import com.shopping.dao.CartDao;
import com.shopping.dao.DataAccessException;
import com.shopping.model.CartItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCartDao implements CartDao {

    private static final String BASE_SELECT =
        "SELECT ci.id, ci.user_id, ci.product_id, ci.quantity, ci.added_at, "
            + "p.product_code, p.name AS product_name, c.name AS category_name, "
            + "p.price, p.discount_percent, p.stock AS available_stock, p.image_path "
            + "FROM cart_items ci "
            + "JOIN products p ON ci.product_id = p.id "
            + "JOIN categories c ON p.category_id = c.id";

    @Override
    public List<CartItem> findByUserId(int userId) {
        String sql = BASE_SELECT + " WHERE ci.user_id = ? ORDER BY ci.added_at ASC, ci.id ASC";
        List<CartItem> items = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapCartItem(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load shopping cart: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<CartItem> findItem(int userId, int productId) {
        String sql = BASE_SELECT + " WHERE ci.user_id = ? AND ci.product_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapCartItem(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find cart item: " + e.getMessage(), e);
        }
    }

    @Override
    public void upsertItem(int userId, int productId, int quantity) {
        String sql = "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE quantity = VALUES(quantity)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update cart item: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateQuantity(int userId, int productId, int quantity) {
        String sql = "UPDATE cart_items SET quantity = ? WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, userId);
            ps.setInt(3, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update cart quantity: " + e.getMessage(), e);
        }
    }

    @Override
    public void removeItem(int userId, int productId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to remove cart item: " + e.getMessage(), e);
        }
    }

    @Override
    public void clearCart(int userId) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            clearCart(conn, userId);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to clear shopping cart: " + e.getMessage(), e);
        }
    }

    @Override
    public void clearCart(Connection conn, int userId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to clear shopping cart: " + e.getMessage(), e);
        }
    }

    @Override
    public int countItems(int userId) {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM cart_items WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count cart items: " + e.getMessage(), e);
        }
    }

    private CartItem mapCartItem(ResultSet rs) throws SQLException {
        CartItem item = new CartItem(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getInt("product_id"),
            rs.getString("product_code"),
            rs.getString("product_name"),
            rs.getString("category_name"),
            rs.getBigDecimal("price"),
            rs.getBigDecimal("discount_percent"),
            rs.getInt("available_stock"),
            rs.getString("image_path"),
            rs.getInt("quantity")
        );
        item.setAddedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("added_at")));
        return item;
    }
}
