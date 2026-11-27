package com.marketplace.service;

import com.marketplace.exception.AuthorizationException;
import com.marketplace.exception.ResourceNotFoundException;
import com.marketplace.exception.ValidationException;
import com.marketplace.model.*;
import com.marketplace.repository.ProjectRepository;
import com.marketplace.repository.UserRepository;
import com.marketplace.util.SkillMatchUtil;
import com.marketplace.util.ValidationUtil;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing project postings, lifecycles, and search functionality.
 */
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public ProjectService() {
        this(new ProjectRepository(), new UserRepository());
    }

    public Project createProject(int clientId, String title, String description, String category,
                                 List<String> skills, double budget, LocalDate deadline) {
        User user = userRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with ID: " + clientId));

        if (user.getRole() != Role.CLIENT) {
            throw new AuthorizationException("Only Clients can post projects.");
        }
        if (user.isBlocked()) {
            throw new AuthorizationException("Blocked users cannot post projects.");
        }

        ValidationUtil.requireNonBlank(title, "Project title");
        ValidationUtil.requireNonBlank(description, "Project description");
        ValidationUtil.requireNonBlank(category, "Project category");
        ValidationUtil.validatePositive(budget, "Budget");
        ValidationUtil.validateDeadline(deadline);

        Project project = new Project(clientId, title.trim(), description.trim(), category.trim(), budget, deadline);
        if (skills != null) {
            project.setSkillsRequired(skills);
        }
        return projectRepository.save(project);
    }

    public Project updateProject(int requesterId, int projectId, String title, String description,
                                 String category, List<String> skills, double budget, LocalDate deadline) {
        Project project = getProjectById(projectId);

        if (project.getClientId() != requesterId) {
            User user = userRepository.findById(requesterId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            if (user.getRole() != Role.ADMIN) {
                throw new AuthorizationException("You are not authorized to update this project.");
            }
        }

        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new ValidationException("Only OPEN projects can be edited.");
        }

        ValidationUtil.requireNonBlank(title, "Project title");
        ValidationUtil.requireNonBlank(description, "Project description");
        ValidationUtil.requireNonBlank(category, "Project category");
        ValidationUtil.validatePositive(budget, "Budget");
        ValidationUtil.validateDeadline(deadline);

        project.setTitle(title.trim());
        project.setDescription(description.trim());
        project.setCategory(category.trim());
        project.setBudget(budget);
        project.setDeadline(deadline);
        if (skills != null) {
            project.setSkillsRequired(skills);
        }

        projectRepository.update(project);
        return project;
    }

    public void deleteProject(int requesterId, int projectId) {
        Project project = getProjectById(projectId);
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (requester.getRole() != Role.ADMIN && project.getClientId() != requesterId) {
            throw new AuthorizationException("You are not authorized to delete this project.");
        }

        if (project.getStatus() == ProjectStatus.IN_PROGRESS && requester.getRole() != Role.ADMIN) {
            throw new ValidationException("Active projects cannot be deleted by clients.");
        }

        projectRepository.deleteById(projectId);
    }

    public Project getProjectById(int id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public List<Project> getClientProjects(int clientId) {
        return projectRepository.findByClientId(clientId);
    }

    public List<Project> getFreelancerProjects(int freelancerId) {
        return projectRepository.findByHiredFreelancerId(freelancerId);
    }

    /**
     * Searches and filters projects using Java streams and Searchable interface.
     * Optionally ranks results by SkillMatch score.
     */
    public List<Project> searchProjects(String keyword, String category, Double minBudget,
                                       Double maxBudget, ProjectStatus statusFilter,
                                       List<String> freelancerSkills) {
        return projectRepository.findAll().stream()
                .filter(p -> statusFilter == null || p.getStatus() == statusFilter)
                .filter(p -> p.matchesKeyword(keyword))
                .filter(p -> p.matchesCategory(category))
                .filter(p -> p.matchesBudget(minBudget != null ? minBudget : 0, maxBudget != null ? maxBudget : 0))
                .sorted((p1, p2) -> {
                    if (freelancerSkills != null && !freelancerSkills.isEmpty()) {
                        double score2 = SkillMatchUtil.calculateMatchPercentage(p2.getSkillsRequired(), freelancerSkills);
                        double score1 = SkillMatchUtil.calculateMatchPercentage(p1.getSkillsRequired(), freelancerSkills);
                        int scoreComp = Double.compare(score2, score1);
                        if (scoreComp != 0) return scoreComp;
                    }
                    return Integer.compare(p2.getId(), p1.getId());
                })
                .collect(Collectors.toList());
    }

    /**
     * Changes project status enforcing state machine constraints.
     */
    public Project updateStatus(int requesterId, int projectId, ProjectStatus nextStatus) {
        Project project = getProjectById(projectId);
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean isClient = project.getClientId() == requesterId;
        boolean isHiredFreelancer = project.getHiredFreelancerId() != null && project.getHiredFreelancerId() == requesterId;
        boolean isAdmin = requester.getRole() == Role.ADMIN;

        if (!isClient && !isHiredFreelancer && !isAdmin) {
            throw new AuthorizationException("You do not have permission to transition status on this project.");
        }

        // Enforce role-based state changes
        if (nextStatus == ProjectStatus.SUBMITTED && !isHiredFreelancer && !isAdmin) {
            throw new AuthorizationException("Only the hired freelancer can submit work for review.");
        }
        if (nextStatus == ProjectStatus.COMPLETED && !isClient && !isAdmin) {
            throw new AuthorizationException("Only the project client can mark work as completed.");
        }

        project.transitionTo(nextStatus);
        projectRepository.updateStatus(projectId, project.getStatus(), project.getHiredFreelancerId());
        return project;
    }
}
