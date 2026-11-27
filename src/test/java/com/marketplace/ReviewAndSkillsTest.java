package com.marketplace;

import com.marketplace.exception.ValidationException;
import com.marketplace.model.*;
import com.marketplace.service.*;
import com.marketplace.util.SkillMatchUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReviewAndSkillsTest extends BaseTest {

    private UserService userService;
    private ProjectService projectService;
    private ProposalService proposalService;
    private ReviewService reviewService;
    private StatisticsService statisticsService;

    private User client;
    private User dev;
    private Project project;

    @BeforeEach
    void setUpProject() {
        userService = new UserService();
        projectService = new ProjectService();
        proposalService = new ProposalService();
        reviewService = new ReviewService();
        statisticsService = new StatisticsService();
        client = userService.register("review_client", "Pass12345", Role.CLIENT, "Review Client", "rev_c@test.com");
        dev = userService.register("review_dev", "Pass12345", Role.FREELANCER, "Review Dev", "rev_d@test.com");

        project = projectService.createProject(
                client.getId(),
                "Completed Project",
                "Project to test reviews",
                "Web",
                List.of("Java", "SQLite", "HTML"),
                1000.0,
                LocalDate.now().plusDays(10)
        );

        Proposal prop = proposalService.submitProposal(dev.getId(), project.getId(), "Ready to work", 1000.0, 5);
        proposalService.acceptProposal(client.getId(), prop.getId());
    }

    @Test
    @DisplayName("Cannot review project before status is COMPLETED")
    void testCannotReviewIncompleteProject() {
        assertThrows(ValidationException.class, () ->
            reviewService.submitReview(client.getId(), project.getId(), 5, "Great work before completion!")
        );
    }

    @Test
    @DisplayName("Should successfully submit review and recalculate freelancer average rating")
    void testSubmitReviewAndAverageRating() {
        // Transition project to SUBMITTED then COMPLETED
        projectService.updateStatus(dev.getId(), project.getId(), ProjectStatus.SUBMITTED);
        projectService.updateStatus(client.getId(), project.getId(), ProjectStatus.COMPLETED);

        // Client submits 5-star review
        Review r1 = reviewService.submitReview(client.getId(), project.getId(), 5, "Outstanding deliverables!");
        assertNotNull(r1);
        assertEquals(5, r1.getRating());

        // Freelancer should now have 5.0 average rating with 1 review
        Freelancer updatedDev = (Freelancer) userService.getUserById(dev.getId());
        assertEquals(5.0, updatedDev.getAverageRating(), 0.01);
        assertEquals(1, updatedDev.getReviewCount());

        // Two-way review: Freelancer also reviews Client
        Review r2 = reviewService.submitReview(dev.getId(), project.getId(), 4, "Clear requirements and fast payment.");
        assertNotNull(r2);
        assertEquals(4, r2.getRating());
    }

    @Test
    @DisplayName("Should validate rating range between 1 and 5")
    void testRatingBoundaryValidation() {
        projectService.updateStatus(dev.getId(), project.getId(), ProjectStatus.SUBMITTED);
        projectService.updateStatus(client.getId(), project.getId(), ProjectStatus.COMPLETED);

        assertThrows(ValidationException.class, () ->
            reviewService.submitReview(client.getId(), project.getId(), 0, "Too low rating")
        );
        assertThrows(ValidationException.class, () ->
            reviewService.submitReview(client.getId(), project.getId(), 6, "Too high rating")
        );
    }

    @Test
    @DisplayName("SkillMatchUtil should accurately calculate match percentages")
    void testSkillMatchingCalculations() {
        List<String> required = List.of("Java", "SQLite", "Docker", "AWS");
        List<String> devSkills = List.of("java", "sqlite", "react");

        double match = SkillMatchUtil.calculateMatchPercentage(required, devSkills);
        // 2 matched out of 4 = 50.0%
        assertEquals(50.0, match, 0.01);

        // 100% match if requirements empty
        assertEquals(100.0, SkillMatchUtil.calculateMatchPercentage(List.of(), devSkills));

        // 0% match if freelancer has no skills
        assertEquals(0.0, SkillMatchUtil.calculateMatchPercentage(required, List.of()));
    }

    @Test
    @DisplayName("StatisticsService calculates SDG 8 impact score and metrics")
    void testPlatformStatistics() {
        var stats = statisticsService.getPlatformStatistics();
        assertNotNull(stats);
        assertTrue(stats.containsKey("totalUsers"));
        assertTrue(stats.containsKey("totalProjects"));
        assertTrue(stats.containsKey("sdg8ImpactScore"));
    }
}
