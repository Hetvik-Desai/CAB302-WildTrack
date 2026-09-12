package com.wildtrack.dao;

import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite implementation of {@link UserDAO}. Each method opens and closes its
 * own connection so resources are released even if a query fails.
 */
public class SqliteUserDAO implements UserDAO {
    // =====================================================================
    // Fields
    // =====================================================================

    private final ConnectionProvider connectionProvider;

    // =====================================================================
    // Constructors
    // =====================================================================

    /**
     * Accepts a connection provider so this DAO can work with the real database
     * or a test database.
     */
    public SqliteUserDAO(ConnectionProvider connectionProvider) {

        this.connectionProvider = connectionProvider;

    }

    // =====================================================================
    // Public API - Reads
    // =====================================================================

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRowToUser(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find user by username: " + username, e);
        }
    }

    // function to find users by their email ID
    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRowToUser(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find user by email: " + email, e);
        }
    }

    @Override
    public Optional<User> findById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRowToUser(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Failed to find user by id: " + userId, e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY username";
        List<User> users = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
            return users;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to load all users", e);
        }
    }

    // =====================================================================
    // Public API - Writes
    // =====================================================================

    @Override
    public User insert(User user) {
        String sql = "INSERT INTO users (username, email, password_hash, role, is_active) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getRole().name());
            stmt.setInt(5, user.isActive() ? 1 : 0);

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    // Keep the in-memory object consistent with the inserted database row.
                    user.setUserId(keys.getInt(1));
                }
            }
            return user;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert user: " + user.getUsername(), e);
        }
    }

    @Override
    public boolean updateRole(int userId, User.Role newRole) {
        String sql = "UPDATE users SET role = ?, updated_at = datetime('now') WHERE user_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newRole.name());
            stmt.setInt(2, userId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update role for user id: " + userId, e);
        }
    }

    @Override
    public void setActive(int userId, boolean active) {
        String sql = "UPDATE users SET is_active = ?, updated_at = datetime('now') WHERE user_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, active ? 1 : 0);
            stmt.setInt(2, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Failed to update active status for user id: " + userId, e);
        }
    }

    // =====================================================================
    // Private Helpers
    // =====================================================================

    private User mapRowToUser(ResultSet rs) throws SQLException {
        // Keep column-to-field conversion in one place for all read queries.
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(User.Role.valueOf(rs.getString("role")));
        // SQLite stores booleans as integers, while the Java model uses boolean.
        user.setActive(rs.getInt("is_active") == 1);
        user.setCreatedAt(rs.getString("created_at"));
        user.setUpdatedAt(rs.getString("updated_at"));
        return user;
    }
}