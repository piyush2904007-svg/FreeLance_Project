package com.marketplace.repository;

import com.marketplace.model.Proposal;
import com.marketplace.model.ProposalStatus;
import com.marketplace.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC DAO for Proposals.
 */
public class ProposalRepository implements Repository<Proposal, Integer> {

    private final DatabaseManager dbManager;

    public ProposalRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public ProposalRepository() {
        this.dbManager = null;
    }

    private Connection getConnection() throws SQLException {
        return (dbManager != null ? dbManager : DatabaseManager.getInstance()).getConnection();
    }

    @Override
    public Proposal save(Proposal proposal) {
        String sql = """
            INSERT INTO proposals (project_id, freelancer_id, cover_letter, bid_amount, delivery_days, status, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?);
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, proposal.getProjectId());
            ps.setInt(2, proposal.getFreelancerId());
            ps.setString(3, proposal.getCoverLetter());
            ps.setDouble(4, proposal.getBidAmount());
            ps.setInt(5, proposal.getDeliveryDays());
            ps.setString(6, proposal.getStatus().name());
            ps.setString(7, proposal.getCreatedAt().toString());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    proposal.setId(rs.getInt(1));
                }
            }
            return proposal;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving proposal: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Proposal> findById(Integer id) {
        String sql = """
            SELECT pr.*, p.title AS project_title, u.full_name AS freelancer_name, u.average_rating AS freelancer_rating
            FROM proposals pr
            JOIN projects p ON pr.project_id = p.id
            JOIN users u ON pr.freelancer_id = u.id
            WHERE pr.id = ?;
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToProposal(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding proposal by id: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<Proposal> findByProjectAndFreelancer(int projectId, int freelancerId) {
        String sql = """
            SELECT pr.*, p.title AS project_title, u.full_name AS freelancer_name, u.average_rating AS freelancer_rating
            FROM proposals pr
            JOIN projects p ON pr.project_id = p.id
            JOIN users u ON pr.freelancer_id = u.id
            WHERE pr.project_id = ? AND pr.freelancer_id = ?;
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, freelancerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToProposal(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding proposal by project & freelancer: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<Proposal> findByProjectId(int projectId) {
        String sql = """
            SELECT pr.*, p.title AS project_title, u.full_name AS freelancer_name, u.average_rating AS freelancer_rating
            FROM proposals pr
            JOIN projects p ON pr.project_id = p.id
            JOIN users u ON pr.freelancer_id = u.id
            WHERE pr.project_id = ?
            ORDER BY pr.id DESC;
        """;
        List<Proposal> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToProposal(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding proposals by project: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Proposal> findByFreelancerId(int freelancerId) {
        String sql = """
            SELECT pr.*, p.title AS project_title, u.full_name AS freelancer_name, u.average_rating AS freelancer_rating
            FROM proposals pr
            JOIN projects p ON pr.project_id = p.id
            JOIN users u ON pr.freelancer_id = u.id
            WHERE pr.freelancer_id = ?
            ORDER BY pr.id DESC;
        """;
        List<Proposal> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, freelancerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToProposal(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding proposals by freelancer: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Proposal> findAll() {
        String sql = """
            SELECT pr.*, p.title AS project_title, u.full_name AS freelancer_name, u.average_rating AS freelancer_rating
            FROM proposals pr
            JOIN projects p ON pr.project_id = p.id
            JOIN users u ON pr.freelancer_id = u.id
            ORDER BY pr.id DESC;
        """;
        List<Proposal> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToProposal(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all proposals: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Proposal proposal) {
        String sql = """
            UPDATE proposals SET cover_letter = ?, bid_amount = ?, delivery_days = ?, status = ?
            WHERE id = ?;
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, proposal.getCoverLetter());
            ps.setDouble(2, proposal.getBidAmount());
            ps.setInt(3, proposal.getDeliveryDays());
            ps.setString(4, proposal.getStatus().name());
            ps.setInt(5, proposal.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating proposal: " + e.getMessage(), e);
        }
    }

    public boolean updateStatus(int proposalId, ProposalStatus status) {
        String sql = "UPDATE proposals SET status = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, proposalId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating proposal status: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM proposals WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting proposal: " + e.getMessage(), e);
        }
    }

    private Proposal mapRowToProposal(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int projectId = rs.getInt("project_id");
        String projectTitle = rs.getString("project_title");
        int freelancerId = rs.getInt("freelancer_id");
        String freelancerName = rs.getString("freelancer_name");
        double freelancerRating = rs.getDouble("freelancer_rating");
        String coverLetter = rs.getString("cover_letter");
        double bidAmount = rs.getDouble("bid_amount");
        int deliveryDays = rs.getInt("delivery_days");
        ProposalStatus status = ProposalStatus.valueOf(rs.getString("status"));
        LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));

        return new Proposal(id, projectId, projectTitle, freelancerId, freelancerName,
                freelancerRating, coverLetter, bidAmount, deliveryDays, status, createdAt);
    }
}
