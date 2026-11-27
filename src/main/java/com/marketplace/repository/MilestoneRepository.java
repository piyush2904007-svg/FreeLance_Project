package com.marketplace.repository;

import com.marketplace.model.Milestone;
import com.marketplace.model.MilestoneStatus;
import com.marketplace.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC DAO for Milestone / Escrow management.
 */
public class MilestoneRepository implements Repository<Milestone, Integer> {

    private final DatabaseManager dbManager;

    public MilestoneRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public MilestoneRepository() {
        this.dbManager = null;
    }

    private Connection getConnection() throws SQLException {
        return (dbManager != null ? dbManager : DatabaseManager.getInstance()).getConnection();
    }

    @Override
    public Milestone save(Milestone milestone) {
        String sql = """
            INSERT INTO milestones (project_id, title, description, amount, status, created_at)
            VALUES (?, ?, ?, ?, ?, ?);
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, milestone.getProjectId());
            ps.setString(2, milestone.getTitle());
            ps.setString(3, milestone.getDescription());
            ps.setDouble(4, milestone.getAmount());
            ps.setString(5, milestone.getStatus().name());
            ps.setString(6, milestone.getCreatedAt().toString());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    milestone.setId(rs.getInt(1));
                }
            }
            return milestone;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving milestone: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Milestone> findById(Integer id) {
        String sql = "SELECT * FROM milestones WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToMilestone(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding milestone: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<Milestone> findByProjectId(int projectId) {
        String sql = "SELECT * FROM milestones WHERE project_id = ? ORDER BY id ASC;";
        List<Milestone> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToMilestone(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding milestones by project: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Milestone> findAll() {
        String sql = "SELECT * FROM milestones ORDER BY id ASC;";
        List<Milestone> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToMilestone(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all milestones: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Milestone entity) {
        String sql = "UPDATE milestones SET title = ?, description = ?, amount = ?, status = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getTitle());
            ps.setString(2, entity.getDescription());
            ps.setDouble(3, entity.getAmount());
            ps.setString(4, entity.getStatus().name());
            ps.setInt(5, entity.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating milestone: " + e.getMessage(), e);
        }
    }

    public boolean updateStatus(int milestoneId, MilestoneStatus status) {
        String sql = "UPDATE milestones SET status = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, milestoneId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating milestone status: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM milestones WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting milestone: " + e.getMessage(), e);
        }
    }

    private Milestone mapRowToMilestone(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int projectId = rs.getInt("project_id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        double amount = rs.getDouble("amount");
        MilestoneStatus status = MilestoneStatus.valueOf(rs.getString("status"));
        LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));
        return new Milestone(id, projectId, title, description, amount, status, createdAt);
    }
}
