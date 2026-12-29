package com.shopping.dao.impl;

import com.shopping.config.DatabaseConfig;
import com.shopping.dao.DataAccessException;
import com.shopping.dao.UserDao;
import com.shopping.model.Admin;
import com.shopping.model.Customer;
import com.shopping.model.Role;
import com.shopping.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of UserDao supporting polymorphic Admin/Customer mapping.
 */
public class JdbcUserDao implements UserDao {

    private static final String BASE_SELECT =
        "SELECT id, user_code, full_name, email, phone, address, password_hash, role, "
            + "security_question, security_answer_hash, active, created_at, updated_at "
            + "FROM users";

    @Override
    public Optional<User> findById(int id) {
        String sql = BASE_SELECT + " WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapUser(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find user by ID: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = BASE_SELECT + " WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapUser(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find user by email: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = BASE_SELECT + " ORDER BY role ASC, full_name ASC";
        List<User> users = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapUser(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load users: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> search(String keyword, Role roleFilter) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(full_name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(user_code) LIKE ? OR phone LIKE ?)");
            String like = "%" + keyword.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add("%" + keyword.trim() + "%");
        }
        if (roleFilter != null) {
            sql.append(" AND role = ?");
            params.add(roleFilter.name());
        }
        sql.append(" ORDER BY role ASC, full_name ASC");

        List<User> users = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
            return users;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search users: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check email existence: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByEmailExcludingId(String email, int excludeUserId) {
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) AND id <> ? LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, excludeUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check duplicate email: " + e.getMessage(), e);
        }
    }

    @Override
    public String nextUserCode(Role role) {
        String prefix = role == Role.ADMIN ? "A" : "C";
        try (Connection conn = DatabaseConfig.getConnection()) {
            return JdbcHelper.nextCode(conn, "users", "user_code", prefix, 3);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to generate user code: " + e.getMessage(), e);
        }
    }

    @Override
    public User insert(User user) {
        String sql = "INSERT INTO users "
            + "(user_code, full_name, email, phone, address, password_hash, role, "
            + "security_question, security_answer_hash, active) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (user.getCode() == null || user.getCode().isBlank()) {
                user.setCode(JdbcHelper.nextCode(conn, "users", "user_code",
                    user.getRole() == Role.ADMIN ? "A" : "C", 3));
            }
            ps.setString(1, user.getCode());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getAddress());
            ps.setString(6, user.getPasswordHash());
            ps.setString(7, user.getRole().name());
            ps.setString(8, user.getSecurityQuestion());
            ps.setString(9, user.getSecurityAnswerHash());
            ps.setBoolean(10, user.isActive());
            ps.executeUpdate();
            user.setId(JdbcHelper.extractGeneratedKey(ps, "user"));
            return user;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to register user: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateProfile(User user) {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, address = ?, "
            + "security_question = ?, security_answer_hash = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getAddress());
            ps.setString(5, user.getSecurityQuestion());
            ps.setString(6, user.getSecurityAnswerHash());
            ps.setInt(7, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update user profile: " + e.getMessage(), e);
        }
    }

    @Override
    public void updatePassword(int userId, String newPasswordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update password: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateActiveStatus(int userId, boolean active) {
        String sql = "UPDATE users SET active = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update user status: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(
                "Cannot delete user (they may have existing orders). Consider deactivating instead.", e);
        }
    }

    @Override
    public int countByRole(Role role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count users: " + e.getMessage(), e);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        Role role = Role.fromDb(rs.getString("role"));
        User user = role == Role.ADMIN ? new Admin() : new Customer();
        user.setId(rs.getInt("id"));
        user.setCode(rs.getString("user_code"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setSecurityQuestion(rs.getString("security_question"));
        user.setSecurityAnswerHash(rs.getString("security_answer_hash"));
        user.setActive(rs.getBoolean("active"));
        user.setCreatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("created_at")));
        user.setUpdatedAt(JdbcHelper.toLocalDateTime(rs.getTimestamp("updated_at")));
        return user;
    }
}
