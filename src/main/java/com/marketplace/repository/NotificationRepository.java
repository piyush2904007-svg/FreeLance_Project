package com.marketplace.repository;

import com.marketplace.model.Notification;
import com.marketplace.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC DAO for user notifications.
 */
public class NotificationRepository implements Repository<Notification, Integer> {

    private final DatabaseManager dbManager;

    public NotificationRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public NotificationRepository() {
        this.dbManager = null;
    }

    private Connection getConnection() throws SQLException {
        return (dbManager != null ? dbManager : DatabaseManager.getInstance()).getConnection();
    }

    @Override
    public Notification save(Notification notification) {
        String sql = """
            INSERT INTO notifications (user_id, message, is_read, created_at)
            VALUES (?, ?, ?, ?);
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, notification.getUserId());
            ps.setString(2, notification.getMessage());
            ps.setInt(3, notification.isRead() ? 1 : 0);
            ps.setString(4, notification.getCreatedAt().toString());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    notification.setId(rs.getInt(1));
                }
            }
            return notification;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving notification: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Notification> findById(Integer id) {
        String sql = "SELECT * FROM notifications WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToNotification(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding notification: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<Notification> findByUserId(int userId) {
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY id DESC;";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToNotification(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user notifications: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Notification> findAll() {
        String sql = "SELECT * FROM notifications ORDER BY id DESC;";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToNotification(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all notifications: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Notification entity) {
        String sql = "UPDATE notifications SET message = ?, is_read = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getMessage());
            ps.setInt(2, entity.isRead() ? 1 : 0);
            ps.setInt(3, entity.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating notification: " + e.getMessage(), e);
        }
    }

    public boolean markAsRead(int notificationId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error marking notification read: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM notifications WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting notification: " + e.getMessage(), e);
        }
    }

    private Notification mapRowToNotification(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int userId = rs.getInt("user_id");
        String message = rs.getString("message");
        boolean isRead = rs.getInt("is_read") == 1;
        LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));
        return new Notification(id, userId, message, isRead, createdAt);
    }
}
