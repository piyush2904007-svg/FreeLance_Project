package com.marketplace.repository;

import com.marketplace.model.Project;
import com.marketplace.model.ProjectStatus;
import com.marketplace.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC DAO for Project entity.
 */
public class ProjectRepository implements Repository<Project, Integer> {

    private final DatabaseManager dbManager;

    public ProjectRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public ProjectRepository() {
        this.dbManager = null;
    }

    private Connection getConnection() throws SQLException {
        return (dbManager != null ? dbManager : DatabaseManager.getInstance()).getConnection();
    }

    @Override
    public Project save(Project project) {
        String sql = """
            INSERT INTO projects (client_id, title, description, category, skills_required, budget, deadline, status, hired_freelancer_id, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, project.getClientId());
            ps.setString(2, project.getTitle());
            ps.setString(3, project.getDescription());
            ps.setString(4, project.getCategory());
            ps.setString(5, project.getSkillsAsCsv());
            ps.setDouble(6, project.getBudget());
            ps.setString(7, project.getDeadline().toString());
            ps.setString(8, project.getStatus().name());

            if (project.getHiredFreelancerId() != null) {
                ps.setInt(9, project.getHiredFreelancerId());
            } else {
                ps.setNull(9, Types.INTEGER);
            }

            ps.setString(10, project.getCreatedAt().toString());
            ps.setString(11, project.getUpdatedAt().toString());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    project.setId(rs.getInt(1));
                }
            }
            return project;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving project: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Project> findById(Integer id) {
        String sql = """
            SELECT p.*, c.full_name AS client_name, f.full_name AS freelancer_name
            FROM projects p
            JOIN users c ON p.client_id = c.id
            LEFT JOIN users f ON p.hired_freelancer_id = f.id
            WHERE p.id = ?;
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToProject(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding project by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Project> findAll() {
        String sql = """
            SELECT p.*, c.full_name AS client_name, f.full_name AS freelancer_name
            FROM projects p
            JOIN users c ON p.client_id = c.id
            LEFT JOIN users f ON p.hired_freelancer_id = f.id
            ORDER BY p.id DESC;
        """;
        List<Project> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToProject(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching projects: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Project> findByClientId(int clientId) {
        String sql = """
            SELECT p.*, c.full_name AS client_name, f.full_name AS freelancer_name
            FROM projects p
            JOIN users c ON p.client_id = c.id
            LEFT JOIN users f ON p.hired_freelancer_id = f.id
            WHERE p.client_id = ?
            ORDER BY p.id DESC;
        """;
        List<Project> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToProject(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching client projects: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Project> findByHiredFreelancerId(int freelancerId) {
        String sql = """
            SELECT p.*, c.full_name AS client_name, f.full_name AS freelancer_name
            FROM projects p
            JOIN users c ON p.client_id = c.id
            LEFT JOIN users f ON p.hired_freelancer_id = f.id
            WHERE p.hired_freelancer_id = ?
            ORDER BY p.id DESC;
        """;
        List<Project> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, freelancerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToProject(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching freelancer projects: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Project project) {
        String sql = """
            UPDATE projects SET title = ?, description = ?, category = ?, skills_required = ?, budget = ?, deadline = ?, status = ?, hired_freelancer_id = ?, updated_at = ?
            WHERE id = ?;
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, project.getTitle());
            ps.setString(2, project.getDescription());
            ps.setString(3, project.getCategory());
            ps.setString(4, project.getSkillsAsCsv());
            ps.setDouble(5, project.getBudget());
            ps.setString(6, project.getDeadline().toString());
            ps.setString(7, project.getStatus().name());

            if (project.getHiredFreelancerId() != null) {
                ps.setInt(8, project.getHiredFreelancerId());
            } else {
                ps.setNull(8, Types.INTEGER);
            }

            ps.setString(9, LocalDateTime.now().toString());
            ps.setInt(10, project.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating project: " + e.getMessage(), e);
        }
    }

    public boolean updateStatus(int projectId, ProjectStatus status, Integer hiredFreelancerId) {
        String sql = """
            UPDATE projects SET status = ?, hired_freelancer_id = ?, updated_at = ?
            WHERE id = ?;
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            if (hiredFreelancerId != null) {
                ps.setInt(2, hiredFreelancerId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, LocalDateTime.now().toString());
            ps.setInt(4, projectId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating project status: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM projects WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting project: " + e.getMessage(), e);
        }
    }

    private Project mapRowToProject(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int clientId = rs.getInt("client_id");
        String clientName = rs.getString("client_name");
        String title = rs.getString("title");
        String description = rs.getString("description");
        String category = rs.getString("category");
        String skillsCsv = rs.getString("skills_required");
        double budget = rs.getDouble("budget");
        LocalDate deadline = LocalDate.parse(rs.getString("deadline"));
        ProjectStatus status = ProjectStatus.valueOf(rs.getString("status"));
        
        int hiredIdRaw = rs.getInt("hired_freelancer_id");
        Integer hiredFreelancerId = rs.wasNull() ? null : hiredIdRaw;
        String hiredFreelancerName = rs.getString("freelancer_name");
        LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));
        LocalDateTime updatedAt = LocalDateTime.parse(rs.getString("updated_at"));

        Project project = new Project(id, clientId, clientName, title, description, category,
                null, budget, deadline, status, hiredFreelancerId, hiredFreelancerName, createdAt, updatedAt);
        project.setSkillsFromCsv(skillsCsv);
        return project;
    }
}
