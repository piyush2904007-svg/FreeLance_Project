package com.marketplace.model;

import com.marketplace.exception.InvalidStatusTransitionException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Entity representing a freelance project posted by a client.
 * Demonstrates:
 * - Interface Implementation: Implements Searchable.
 * - Encapsulation & Validation.
 * - Domain State Transitions.
 */
public class Project implements Searchable {
    private int id;
    private int clientId;
    private String clientName;
    private String title;
    private String description;
    private String category;
    private List<String> skillsRequired;
    private double budget;
    private LocalDate deadline;
    private ProjectStatus status;
    private Integer hiredFreelancerId;
    private String hiredFreelancerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Project() {
        this.status = ProjectStatus.OPEN;
        this.skillsRequired = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Project(int clientId, String title, String description, String category,
                   double budget, LocalDate deadline) {
        this();
        this.clientId = clientId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.budget = budget;
        this.deadline = deadline;
    }

    public Project(int id, int clientId, String clientName, String title, String description,
                   String category, List<String> skillsRequired, double budget,
                   LocalDate deadline, ProjectStatus status, Integer hiredFreelancerId,
                   String hiredFreelancerName, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.clientId = clientId;
        this.clientName = clientName;
        this.title = title;
        this.description = description;
        this.category = category;
        this.skillsRequired = skillsRequired != null ? new ArrayList<>(skillsRequired) : new ArrayList<>();
        this.budget = budget;
        this.deadline = deadline;
        this.status = status != null ? status : ProjectStatus.OPEN;
        this.hiredFreelancerId = hiredFreelancerId;
        this.hiredFreelancerName = hiredFreelancerName;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.updatedAt = updatedAt != null ? updatedAt : LocalDateTime.now();
    }

    /**
     * Transition project status with validation.
     * @throws InvalidStatusTransitionException if transition is disallowed.
     */
    public void transitionTo(ProjectStatus nextStatus) {
        if (!this.status.canTransitionTo(nextStatus)) {
            throw new InvalidStatusTransitionException(
                String.format("Cannot transition project #%d from %s to %s", id, status, nextStatus)
            );
        }
        this.status = nextStatus;
        this.updatedAt = LocalDateTime.now();
    }

    // Searchable Interface implementations
    @Override
    public boolean matchesKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return true;
        String lower = keyword.toLowerCase().trim();
        return (title != null && title.toLowerCase().contains(lower)) ||
               (description != null && description.toLowerCase().contains(lower));
    }

    @Override
    public boolean matchesCategory(String cat) {
        if (cat == null || cat.isBlank()) return true;
        return category != null && category.equalsIgnoreCase(cat.trim());
    }

    @Override
    public boolean matchesBudget(double minBudget, double maxBudget) {
        if (minBudget > 0 && this.budget < minBudget) return false;
        if (maxBudget > 0 && this.budget > maxBudget) return false;
        return true;
    }

    @Override
    public boolean matchesSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) return true;
        for (String req : this.skillsRequired) {
            for (String s : skills) {
                if (req.equalsIgnoreCase(s.trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    // Skill helpers
    public void addSkillRequired(String skill) {
        if (skill != null && !skill.isBlank() && !this.skillsRequired.contains(skill.trim())) {
            this.skillsRequired.add(skill.trim());
        }
    }

    public void setSkillsFromCsv(String csv) {
        this.skillsRequired.clear();
        if (csv != null && !csv.isBlank()) {
            Arrays.stream(csv.split(","))
                  .map(String::trim)
                  .filter(s -> !s.isEmpty())
                  .forEach(this::addSkillRequired);
        }
    }

    public String getSkillsAsCsv() {
        return String.join(", ", skillsRequired);
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<String> getSkillsRequired() { return Collections.unmodifiableList(skillsRequired); }
    public void setSkillsRequired(List<String> skillsRequired) {
        this.skillsRequired = skillsRequired != null ? new ArrayList<>(skillsRequired) : new ArrayList<>();
    }

    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }

    public Integer getHiredFreelancerId() { return hiredFreelancerId; }
    public void setHiredFreelancerId(Integer hiredFreelancerId) { this.hiredFreelancerId = hiredFreelancerId; }

    public String getHiredFreelancerName() { return hiredFreelancerName; }
    public void setHiredFreelancerName(String hiredFreelancerName) { this.hiredFreelancerName = hiredFreelancerName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
