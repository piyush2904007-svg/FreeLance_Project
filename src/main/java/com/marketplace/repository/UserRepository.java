package com.marketplace.repository;

import com.marketplace.model.*;
import com.marketplace.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of UserRepository.
 * Uses PreparedStatements for all database operations to prevent SQL Injection.
 */
public class UserRepository implements Repository<User, Integer> {

    private final DatabaseManager dbManager;

    public UserRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public UserRepository() {
        this.dbManager = null;
    }

    private Connection getConnection() throws SQLException {
        return (dbManager != null ? dbManager : DatabaseManager.getInstance()).getConnection();
    }

    @Override
    public User save(User user) {
        String sql = """
            INSERT INTO users (username, password_hash, role, full_name, email, bio, skills, hourly_rate, portfolio_url, average_rating, review_count, is_blocked, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().name());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getEmail());
            ps.setString(6, user.getBio());

            if (user instanceof Freelancer f) {
                ps.setString(7, f.getSkillsAsCsv());
                ps.setDouble(8, f.getHourlyRate());
                ps.setString(9, f.getPortfolioUrl());
                ps.setDouble(10, f.getAverageRating());
                ps.setInt(11, f.getReviewCount());
            } else {
                ps.setNull(7, Types.VARCHAR);
                ps.setDouble(8, 0.0);
                ps.setNull(9, Types.VARCHAR);
                ps.setDouble(10, 0.0);
                ps.setInt(11, 0);
            }

            ps.setInt(12, user.isBlocked() ? 1 : 0);
            ps.setString(13, user.getCreatedAt().toString());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving user: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findById(Integer id) {
        String sql = "SELECT * FROM users WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE LOWER(username) = LOWER(?);";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by username: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?);";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by email: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY id ASC;";
        List<User> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToUser(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing users: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(User user) {
        String sql = """
            UPDATE users SET full_name = ?, email = ?, bio = ?, skills = ?, hourly_rate = ?, portfolio_url = ?
            WHERE id = ?;
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getBio());

            if (user instanceof Freelancer f) {
                ps.setString(4, f.getSkillsAsCsv());
                ps.setDouble(5, f.getHourlyRate());
                ps.setString(6, f.getPortfolioUrl());
            } else {
                ps.setNull(4, Types.VARCHAR);
                ps.setDouble(5, 0.0);
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setInt(7, user.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating user: " + e.getMessage(), e);
        }
    }

    public boolean updateBlockedStatus(int userId, boolean blocked) {
        String sql = "UPDATE users SET is_blocked = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, blocked ? 1 : 0);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating blocked status: " + e.getMessage(), e);
        }
    }

    public boolean updateRating(int userId, double averageRating, int reviewCount) {
        String sql = "UPDATE users SET average_rating = ?, review_count = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, averageRating);
            ps.setInt(2, reviewCount);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating user rating: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM users WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting user: " + e.getMessage(), e);
        }
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");
        Role role = Role.fromString(rs.getString("role"));
        String fullName = rs.getString("full_name");
        String email = rs.getString("email");
        String bio = rs.getString("bio");
        boolean blocked = rs.getInt("is_blocked") == 1;
        LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));

        if (role == Role.CLIENT) {
            return new Client(id, username, passwordHash, fullName, email, bio, blocked, createdAt, 0);
        } else if (role == Role.FREELANCER) {
            double hourlyRate = rs.getDouble("hourly_rate");
            String skillsCsv = rs.getString("skills");
            String portfolioUrl = rs.getString("portfolio_url");
            double avgRating = rs.getDouble("average_rating");
            int reviewCount = rs.getInt("review_count");

            Freelancer freelancer = new Freelancer(id, username, passwordHash, fullName, email, bio, blocked, createdAt,
                    hourlyRate, null, portfolioUrl, avgRating, reviewCount);
            freelancer.setSkillsFromCsv(skillsCsv);
            return freelancer;
        } else {
            return new Admin(id, username, passwordHash, fullName, email, bio, blocked, createdAt);
        }
    }
}
