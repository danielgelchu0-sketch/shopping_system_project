package com.shopping.dao.impl;

import com.shopping.config.DatabaseConfig;
import com.shopping.dao.DataAccessException;
import com.shopping.dao.ProductDao;
import com.shopping.model.Product;
import com.shopping.model.ProductSort;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcProductDao implements ProductDao {

    private static final String BASE_SELECT =
        "SELECT p.id, p.product_code, p.category_id, c.name AS category_name, "
            + "p.name, p.description, p.price, p.discount_percent, p.stock, "
            + "p.image_path, p.active, p.created_at, p.updated_at "
            + "FROM products p "
            + "JOIN categories c ON p.category_id = c.id";

    @Override
    public Optional<Product> findById(int id) {
        String sql = BASE_SELECT + " WHERE p.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapProduct(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find product: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Product> findByCode(String code) {
        String sql = BASE_SELECT + " WHERE LOWER(p.product_code) = LOWER(?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapProduct(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find product by code: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Product> findAll(boolean includeInactive) {
        return search(null, null, null, null, false, ProductSort.NAME_ASC, includeInactive);
    }

    @Override
    public List<Product> search(String keyword, Integer categoryId, BigDecimal minPrice,
                                BigDecimal maxPrice, boolean inStockOnly,
                                ProductSort sortBy, boolean includeInactive) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (!includeInactive) {
            sql.append(" AND p.active = TRUE");
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(p.name) LIKE ? OR LOWER(p.product_code) LIKE ? "
                + "OR LOWER(COALESCE(p.description, '')) LIKE ? OR LOWER(c.name) LIKE ?)");
            String like = "%" + keyword.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append(" AND p.category_id = ?");
            params.add(categoryId);
        }
        if (minPrice != null) {
            sql.append(" AND p.price >= ?");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append(" AND p.price <= ?");
            params.add(maxPrice);
        }
        if (inStockOnly) {
            sql.append(" AND p.stock > 0");
        }

        ProductSort safeSort = sortBy != null ? sortBy : ProductSort.NAME_ASC;
        sql.append(" ORDER BY ").append(safeSort.getSqlOrderBy());

        List<Product> results = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapProduct(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search products: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByName(String name) {
        String sql = "SELECT 1 FROM products WHERE LOWER(name) = LOWER(?) LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check product name: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByNameExcludingId(String name, int excludeProductId) {
        String sql = "SELECT 1 FROM products WHERE LOWER(name) = LOWER(?) AND id <> ? LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, excludeProductId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check duplicate product name: " + e.getMessage(), e);
        }
    }

    @Override
    public String nextProductCode() {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return JdbcHelper.nextCode(conn, "products", "product_code", "P", 3);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to generate product code: " + e.getMessage(), e);
        }
    }

    @Override
    public Product insert(Product product) {
        String sql = "INSERT INTO products "
            + "(product_code, category_id, name, description, price, discount_percent, stock, image_path, active) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (product.getCode() == null || product.getCode().isBlank()) {
                product.setCode(JdbcHelper.nextCode(conn, "products", "product_code", "P", 3));
            }
            ps.setString(1, product.getCode());
            ps.setInt(2, product.getCategoryId());
            ps.setString(3, product.getName());
            ps.setString(4, product.getDescription());
            ps.setBigDecimal(5, product.getPrice());
            ps.setBigDecimal(6, product.getDiscountPercent());
            ps.setInt(7, product.getStock());
            ps.setString(8, product.getImagePath());
            ps.setBoolean(9, product.isActive());
            ps.executeUpdate();
            product.setId(JdbcHelper.extractGeneratedKey(ps, "product"));
            return product;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add product: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Product product) {
        String sql = "UPDATE products SET category_id = ?, name = ?, description = ?, price = ?, "
            + "discount_percent = ?, stock = ?, image_path = ?, active = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getName());
            ps.setString(3, product.getDescription());
            ps.setBigDecimal(4, product.getPrice());
            ps.setBigDecimal(5, product.getDiscountPercent());
            ps.setInt(6, product.getStock());
            ps.setString(7, product.getImagePath());
            ps.setBoolean(8, product.isActive());
            ps.setInt(9, product.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update product: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(
                "Cannot delete product (it appears in past orders). Mark it inactive instead.", e);
        }
    }

    @Override
    public List<Product> findLowStock(int threshold) {
        String sql = BASE_SELECT + " WHERE p.active = TRUE AND p.stock <= ? ORDER BY p.stock ASC, p.name ASC";
        List<Product> results = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapProduct(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load low-stock products: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean decrementStockIfAvailable(Connection conn, int productId, int quantity) {
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to decrement product stock: " + e.getMessage(), e);
        }
    }

    @Override
    public void restoreStock(Connection conn, int productId, int quantity) {
        String sql = "UPDATE products SET stock = stock + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to restore product stock: " + e.getMessage(), e);
        }
    }

    @Override
    public int countAll(boolean includeInactive) {
        String sql = includeInactive
            ? "SELECT COUNT(*) FROM products"
            : "SELECT COUNT(*) FROM products WHERE active = TRUE";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count products: " + e.getMessage(), e);
        }
    }

    @Override
    public int countOutOfStock() {
        String sql = "SELECT COUNT(*) FROM products WHERE active = TRUE AND stock = 0";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count out-of-stock products: " + e.getMessage(), e);
        }
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product(
            rs.getInt("id"),
            rs.getString("product_code"),
            rs.getInt("category_id"),
            rs.getString("category_name"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getBigDecimal("price"),
            rs.getBigDecimal("discount_percent"),
            rs.getInt("stock"),
            rs.getString("image_path"),
            rs.getBoolean("active")
        );
        p.setCreatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at")));
        p.setUpdatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("updated_at")));
        return p;
    }
}
