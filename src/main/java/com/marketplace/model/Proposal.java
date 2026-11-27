package com.marketplace.model;

import java.time.LocalDateTime;

/**
 * Entity representing a freelancer's bid / proposal on a project.
 * Demonstrates Encapsulation.
 */
public class Proposal {
    private int id;
    private int projectId;
    private String projectTitle;
    private int freelancerId;
    private String freelancerName;
    private double freelancerRating;
    private String coverLetter;
    private double bidAmount;
    private int deliveryDays;
    private ProposalStatus status;
    private LocalDateTime createdAt;

    public Proposal() {
        this.status = ProposalStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Proposal(int projectId, int freelancerId, String coverLetter, double bidAmount, int deliveryDays) {
        this();
        this.projectId = projectId;
        this.freelancerId = freelancerId;
        this.coverLetter = coverLetter;
        this.bidAmount = bidAmount;
        this.deliveryDays = deliveryDays;
    }

    public Proposal(int id, int projectId, String projectTitle, int freelancerId, 
                    String freelancerName, double freelancerRating, String coverLetter, 
                    double bidAmount, int deliveryDays, ProposalStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.projectId = projectId;
        this.projectTitle = projectTitle;
        this.freelancerId = freelancerId;
        this.freelancerName = freelancerName;
        this.freelancerRating = freelancerRating;
        this.coverLetter = coverLetter;
        this.bidAmount = bidAmount;
        this.deliveryDays = deliveryDays;
        this.status = status != null ? status : ProposalStatus.PENDING;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public int getFreelancerId() { return freelancerId; }
    public void setFreelancerId(int freelancerId) { this.freelancerId = freelancerId; }

    public String getFreelancerName() { return freelancerName; }
    public void setFreelancerName(String freelancerName) { this.freelancerName = freelancerName; }

    public double getFreelancerRating() { return freelancerRating; }
    public void setFreelancerRating(double freelancerRating) { this.freelancerRating = freelancerRating; }

    public String getCoverLetter() { return coverLetter; }
    public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }

    public double getBidAmount() { return bidAmount; }
    public void setBidAmount(double bidAmount) { this.bidAmount = bidAmount; }

    public int getDeliveryDays() { return deliveryDays; }
    public void setDeliveryDays(int deliveryDays) { this.deliveryDays = deliveryDays; }

    public ProposalStatus getStatus() { return status; }
    public void setStatus(ProposalStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
