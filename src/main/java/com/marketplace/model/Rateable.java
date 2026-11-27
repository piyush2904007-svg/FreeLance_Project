package com.marketplace.model;

/**
 * Interface demonstrating Abstraction for entities that can receive ratings and reviews.
 */
public interface Rateable {
    double getAverageRating();
    int getReviewCount();
    void updateRating(double newRating);
}
