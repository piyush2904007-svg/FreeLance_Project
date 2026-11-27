package com.marketplace.repository;

import com.marketplace.model.Message;
import com.marketplace.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC DAO for in-app messaging between project client and hired freelancer.
 */
public class MessageRepository implements Repository<Message, Integer> {

    private final DatabaseManager dbManager;

    public MessageRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public MessageRepository() {
        this.dbManager = null;
    }

    private Connection getConnection() throws SQLException {
        return (dbManager != null ? dbManager : DatabaseManager.getInstance()).getConnection();
    }

    @Override
    public Message save(Message message) {
        String sql = """
            INSERT INTO messages (project_id, sender_id, receiver_id, content, created_at)
            VALUES (?, ?, ?, ?, ?);
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, message.getProjectId());
            ps.setInt(2, message.getSenderId());
            ps.setInt(3, message.getReceiverId());
            ps.setString(4, message.getContent());
            ps.setString(5, message.getCreatedAt().toString());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    message.setId(rs.getInt(1));
                }
            }
            return message;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving message: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Message> findById(Integer id) {
        String sql = """
            SELECT m.*, u1.full_name AS sender_name, u2.full_name AS receiver_name
            FROM messages m
            JOIN users u1 ON m.sender_id = u1.id
            JOIN users u2 ON m.receiver_id = u2.id
            WHERE m.id = ?;
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToMessage(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding message: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<Message> findByProject(int projectId) {
        String sql = """
            SELECT m.*, u1.full_name AS sender_name, u2.full_name AS receiver_name
            FROM messages m
            JOIN users u1 ON m.sender_id = u1.id
            JOIN users u2 ON m.receiver_id = u2.id
            WHERE m.project_id = ?
            ORDER BY m.id ASC;
        """;
        List<Message> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToMessage(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding messages for project: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Message> findAll() {
        String sql = """
            SELECT m.*, u1.full_name AS sender_name, u2.full_name AS receiver_name
            FROM messages m
            JOIN users u1 ON m.sender_id = u1.id
            JOIN users u2 ON m.receiver_id = u2.id
            ORDER BY m.id ASC;
        """;
        List<Message> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToMessage(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all messages: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Message entity) {
        String sql = "UPDATE messages SET content = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getContent());
            ps.setInt(2, entity.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating message: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM messages WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting message: " + e.getMessage(), e);
        }
    }

    private Message mapRowToMessage(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int projectId = rs.getInt("project_id");
        int senderId = rs.getInt("sender_id");
        String senderName = rs.getString("sender_name");
        int receiverId = rs.getInt("receiver_id");
        String receiverName = rs.getString("receiver_name");
        String content = rs.getString("content");
        LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));
        return new Message(id, projectId, senderId, senderName, receiverId, receiverName, content, createdAt);
    }
}
