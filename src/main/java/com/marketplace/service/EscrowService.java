package com.marketplace.service;

import com.marketplace.exception.AuthorizationException;
import com.marketplace.exception.ResourceNotFoundException;
import com.marketplace.exception.ValidationException;
import com.marketplace.model.Milestone;
import com.marketplace.model.MilestoneStatus;
import com.marketplace.model.Project;
import com.marketplace.repository.MilestoneRepository;
import com.marketplace.repository.ProjectRepository;
import com.marketplace.util.ValidationUtil;

import java.util.List;

/**
 * Service providing simulated escrow ledger and milestone management.
 */
public class EscrowService {

    private final MilestoneRepository milestoneRepository;
    private final ProjectRepository projectRepository;
    private final CommunicationService communicationService;

    public EscrowService(MilestoneRepository milestoneRepository,
                         ProjectRepository projectRepository,
                         CommunicationService communicationService) {
        this.milestoneRepository = milestoneRepository;
        this.projectRepository = projectRepository;
        this.communicationService = communicationService;
    }

    public EscrowService() {
        this(new MilestoneRepository(), new ProjectRepository(), new CommunicationService());
    }

    public Milestone createMilestone(int clientId, int projectId, String title, String description, double amount) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + projectId));

        if (project.getClientId() != clientId) {
            throw new AuthorizationException("Only the project owner can create milestones.");
        }

        ValidationUtil.requireNonBlank(title, "Milestone title");
        ValidationUtil.validatePositive(amount, "Milestone amount");

        Milestone milestone = new Milestone(projectId, title.trim(), description != null ? description.trim() : "", amount);
        Milestone saved = milestoneRepository.save(milestone);

        if (project.getHiredFreelancerId() != null && communicationService != null) {
            communicationService.sendNotification(
                project.getHiredFreelancerId(),
                String.format("New milestone created for '%s': %s ($%.2f)", project.getTitle(), title, amount)
            );
        }

        return saved;
    }

    public Milestone fundMilestone(int clientId, int milestoneId) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found with ID: " + milestoneId));

        Project project = projectRepository.findById(milestone.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (project.getClientId() != clientId) {
            throw new AuthorizationException("Only project client can fund milestones.");
        }

        if (milestone.getStatus() != MilestoneStatus.PENDING) {
            throw new ValidationException("Only PENDING milestones can be funded into escrow.");
        }

        milestoneRepository.updateStatus(milestoneId, MilestoneStatus.FUNDED);
        milestone.setStatus(MilestoneStatus.FUNDED);

        if (project.getHiredFreelancerId() != null && communicationService != null) {
            communicationService.sendNotification(
                project.getHiredFreelancerId(),
                String.format("Milestone funded in escrow: '%s' ($%.2f)", milestone.getTitle(), milestone.getAmount())
            );
        }

        return milestone;
    }

    public Milestone releaseMilestone(int clientId, int milestoneId) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found with ID: " + milestoneId));

        Project project = projectRepository.findById(milestone.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (project.getClientId() != clientId) {
            throw new AuthorizationException("Only project client can release escrow funds.");
        }

        if (milestone.getStatus() != MilestoneStatus.FUNDED) {
            throw new ValidationException("Cannot release an unfunded milestone.");
        }

        milestoneRepository.updateStatus(milestoneId, MilestoneStatus.RELEASED);
        milestone.setStatus(MilestoneStatus.RELEASED);

        if (project.getHiredFreelancerId() != null && communicationService != null) {
            communicationService.sendNotification(
                project.getHiredFreelancerId(),
                String.format("Payment released! $%.2f disbursed for milestone '%s'.",
                        milestone.getAmount(), milestone.getTitle())
            );
        }

        return milestone;
    }

    public List<Milestone> getProjectMilestones(int projectId) {
        return milestoneRepository.findByProjectId(projectId);
    }
}
