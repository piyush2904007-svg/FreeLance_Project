package com.marketplace.repository;

import com.marketplace.model.Review;
import com.marketplace.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC DAO for Review entity.
 */
public class ReviewRepository implements Repository<Review, Integer> {

    private final DatabaseManager dbManager;

    public ReviewRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public ReviewRepository() {
        this.dbManager = null;
    }

    private Connection getConnection() throws SQLException {
        return (dbManager != null ? dbManager : DatabaseManager.getInstance()).getConnection();
    }

    @Override
    public Review save(Review review) {
        String sql = """
            INSERT INTO reviews (project_id, reviewer_id, reviewee_id, rating, comment, created_at)
            VALUES (?, ?, ?, ?, ?, ?);
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, review.getProjectId());
            ps.setInt(2, review.getReviewerId());
            ps.setInt(3, review.getRevieweeId());
            ps.setInt(4, review.getRating());
            ps.setString(5, review.getComment());
            ps.setString(6, review.getCreatedAt().toString());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    review.setId(rs.getInt(1));
                }
            }
            return review;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving review: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Review> findById(Integer id) {
        String sql = """
            SELECT r.*, u1.full_name AS reviewer_name, u2.full_name AS reviewee_name
            FROM reviews r
            JOIN users u1 ON r.reviewer_id = u1.id
            JOIN users u2 ON r.reviewee_id = u2.id
            WHERE r.id = ?;
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToReview(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding review: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<Review> findByRevieweeId(int revieweeId) {
        String sql = """
            SELECT r.*, u1.full_name AS reviewer_name, u2.full_name AS reviewee_name
            FROM reviews r
            JOIN users u1 ON r.reviewer_id = u1.id
            JOIN users u2 ON r.reviewee_id = u2.id
            WHERE r.reviewee_id = ?
            ORDER BY r.id DESC;
        """;
        List<Review> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, revieweeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToReview(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding reviews by reviewee: " + e.getMessage(), e);
        }
        return list;
    }

    public List<Review> findByProjectId(int projectId) {
        String sql = """
            SELECT r.*, u1.full_name AS reviewer_name, u2.full_name AS reviewee_name
            FROM reviews r
            JOIN users u1 ON r.reviewer_id = u1.id
            JOIN users u2 ON r.reviewee_id = u2.id
            WHERE r.project_id = ?
            ORDER BY r.id DESC;
        """;
        List<Review> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToReview(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding reviews by project: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Review> findAll() {
        String sql = """
            SELECT r.*, u1.full_name AS reviewer_name, u2.full_name AS reviewee_name
            FROM reviews r
            JOIN users u1 ON r.reviewer_id = u1.id
            JOIN users u2 ON r.reviewee_id = u2.id
            ORDER BY r.id DESC;
        """;
        List<Review> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToReview(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all reviews: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean update(Review entity) {
        String sql = "UPDATE reviews SET rating = ?, comment = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, entity.getRating());
            ps.setString(2, entity.getComment());
            ps.setInt(3, entity.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating review: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM reviews WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting review: " + e.getMessage(), e);
        }
    }

    private Review mapRowToReview(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int projectId = rs.getInt("project_id");
        int reviewerId = rs.getInt("reviewer_id");
        String reviewerName = rs.getString("reviewer_name");
        int revieweeId = rs.getInt("reviewee_id");
        String revieweeName = rs.getString("reviewee_name");
        int rating = rs.getInt("rating");
        String comment = rs.getString("comment");
        LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));
        return new Review(id, projectId, reviewerId, reviewerName, revieweeId, revieweeName, rating, comment, createdAt);
    }
}
