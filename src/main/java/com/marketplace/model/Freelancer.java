package com.marketplace.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Concrete subclass representing a Freelancer.
 * Demonstrates:
 * - Inheritance: Extends User.
 * - Interface Implementation: Implements Rateable.
 * - Method Overriding & Polymorphism.
 */
public class Freelancer extends User implements Rateable {
    private double hourlyRate;
    private List<String> skills;
    private String portfolioUrl;
    private double averageRating;
    private int reviewCount;
    private int activeContractsCount;

    public Freelancer() {
        super();
        setRole(Role.FREELANCER);
        this.skills = new ArrayList<>();
    }

    public Freelancer(String username, String passwordHash, String fullName, String email, double hourlyRate) {
        super(username, passwordHash, Role.FREELANCER, fullName, email);
        this.hourlyRate = hourlyRate;
        this.skills = new ArrayList<>();
    }

    public Freelancer(int id, String username, String passwordHash, String fullName,
                      String email, String bio, boolean blocked, LocalDateTime createdAt,
                      double hourlyRate, List<String> skills, String portfolioUrl,
                      double averageRating, int reviewCount) {
        super(id, username, passwordHash, Role.FREELANCER, fullName, email, bio, blocked, createdAt);
        this.hourlyRate = hourlyRate;
        this.skills = skills != null ? new ArrayList<>(skills) : new ArrayList<>();
        this.portfolioUrl = portfolioUrl;
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public List<String> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    public void setSkills(List<String> skills) {
        this.skills = skills != null ? new ArrayList<>(skills) : new ArrayList<>();
    }

    public void addSkill(String skill) {
        if (skill != null && !skill.isBlank() && !this.skills.contains(skill.trim())) {
            this.skills.add(skill.trim());
        }
    }

    public void setSkillsFromCsv(String csv) {
        this.skills.clear();
        if (csv != null && !csv.isBlank()) {
            Arrays.stream(csv.split(","))
                  .map(String::trim)
                  .filter(s -> !s.isEmpty())
                  .forEach(this::addSkill);
        }
    }

    public String getSkillsAsCsv() {
        return String.join(", ", skills);
    }

    public String getPortfolioUrl() {
        return portfolioUrl;
    }

    public void setPortfolioUrl(String portfolioUrl) {
        this.portfolioUrl = portfolioUrl;
    }

    public int getActiveContractsCount() {
        return activeContractsCount;
    }

    public void setActiveContractsCount(int activeContractsCount) {
        this.activeContractsCount = activeContractsCount;
    }

    // Rateable interface implementations
    @Override
    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    @Override
    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    @Override
    public void updateRating(double newRating) {
        double currentTotal = this.averageRating * this.reviewCount;
        this.reviewCount++;
        this.averageRating = (currentTotal + newRating) / this.reviewCount;
    }

    @Override
    public String getDashboardSummary() {
        return String.format("Freelancer Profile: %s | Rating: %.1f★ (%d reviews) | Rate: $%.2f/hr | Skills: %s",
                getFullName(), averageRating, reviewCount, hourlyRate, getSkillsAsCsv());
    }

    @Override
    public List<String> getPermissions() {
        return List.of(
            "PROJECT_SEARCH",
            "PROPOSAL_SUBMIT",
            "PROPOSAL_WITHDRAW",
            "WORK_SUBMIT",
            "REVIEW_SUBMIT",
            "PROFILE_EDIT"
        );
    }
}
