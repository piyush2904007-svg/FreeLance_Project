package com.marketplace.service;

import com.marketplace.exception.AuthorizationException;
import com.marketplace.exception.ResourceNotFoundException;
import com.marketplace.exception.ValidationException;
import com.marketplace.model.*;
import com.marketplace.repository.ProjectRepository;
import com.marketplace.repository.ReviewRepository;
import com.marketplace.repository.UserRepository;
import com.marketplace.util.ValidationUtil;

import java.util.List;

/**
 * Service managing two-way reviews and rating updates after project completion.
 */
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final CommunicationService communicationService;

    public ReviewService(ReviewRepository reviewRepository,
                         ProjectRepository projectRepository,
                         UserRepository userRepository,
                         CommunicationService communicationService) {
        this.reviewRepository = reviewRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.communicationService = communicationService;
    }

    public ReviewService() {
        this(new ReviewRepository(), new ProjectRepository(), new UserRepository(), new CommunicationService());
    }

    public Review submitReview(int reviewerId, int projectId, int rating, String comment) {
        ValidationUtil.validateRating(rating);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + projectId));

        if (project.getStatus() != ProjectStatus.COMPLETED) {
            throw new ValidationException("Reviews can only be submitted after a project is COMPLETED.");
        }

        int revieweeId;
        if (reviewerId == project.getClientId()) {
            if (project.getHiredFreelancerId() == null) {
                throw new ValidationException("Cannot review without a hired freelancer.");
            }
            revieweeId = project.getHiredFreelancerId();
        } else if (project.getHiredFreelancerId() != null && reviewerId == project.getHiredFreelancerId()) {
            revieweeId = project.getClientId();
        } else {
            throw new AuthorizationException("Only participants in this project can submit reviews.");
        }

        // Check if already reviewed
        List<Review> existing = reviewRepository.findByProjectId(projectId);
        for (Review r : existing) {
            if (r.getReviewerId() == reviewerId) {
                throw new ValidationException("You have already submitted a review for this project.");
            }
        }

        Review review = new Review(projectId, reviewerId, revieweeId, rating, comment != null ? comment.trim() : "");
        Review saved = reviewRepository.save(review);

        // Update reviewee aggregate rating if Freelancer
        User reviewee = userRepository.findById(revieweeId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewee not found"));
        if (reviewee instanceof Freelancer freelancer) {
            freelancer.updateRating(rating);
            userRepository.updateRating(freelancer.getId(), freelancer.getAverageRating(), freelancer.getReviewCount());
        }

        if (communicationService != null) {
            communicationService.sendNotification(
                revieweeId,
                String.format("You received a %d-star review on '%s'!", rating, project.getTitle())
            );
        }

        return saved;
    }

    public List<Review> getUserReviews(int userId) {
        return reviewRepository.findByRevieweeId(userId);
    }

    public List<Review> getProjectReviews(int projectId) {
        return reviewRepository.findByProjectId(projectId);
    }
}
