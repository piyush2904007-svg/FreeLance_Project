package com.marketplace.web;

import com.marketplace.model.Review;
import com.marketplace.model.User;
import com.marketplace.security.SessionManager;
import com.marketplace.service.ReviewService;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

/**
 * REST controller for reviews and ratings.
 */
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    public ReviewController() {
        this(new ReviewService());
    }

    public void submitReview(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        Map<String, Object> body = ctx.bodyAsClass(Map.class);

        int rating = Integer.parseInt(body.get("rating").toString());
        String comment = (String) body.get("comment");

        Review review = reviewService.submitReview(user.getId(), projectId, rating, comment);
        ctx.status(201).json(review);
    }

    public void getUserReviews(Context ctx) {
        int userId = Integer.parseInt(ctx.pathParam("id"));
        List<Review> list = reviewService.getUserReviews(userId);
        ctx.json(list);
    }

    public void getProjectReviews(Context ctx) {
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        List<Review> list = reviewService.getProjectReviews(projectId);
        ctx.json(list);
    }
}
