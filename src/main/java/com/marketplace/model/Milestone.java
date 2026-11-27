package com.marketplace.model;

import java.time.LocalDateTime;

/**
 * Entity representing an escrow milestone for a project.
 */
public class Milestone {
    private int id;
    private int projectId;
    private String title;
    private String description;
    private double amount;
    private MilestoneStatus status;
    private LocalDateTime createdAt;

    public Milestone() {
        this.status = MilestoneStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Milestone(int projectId, String title, String description, double amount) {
        this();
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.amount = amount;
    }

    public Milestone(int id, int projectId, String title, String description,
                     double amount, MilestoneStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.amount = amount;
        this.status = status != null ? status : MilestoneStatus.PENDING;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public MilestoneStatus getStatus() { return status; }
    public void setStatus(MilestoneStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
