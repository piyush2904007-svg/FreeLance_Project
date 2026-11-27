package com.marketplace.service;

import com.marketplace.exception.AuthorizationException;
import com.marketplace.exception.ResourceNotFoundException;
import com.marketplace.exception.ValidationException;
import com.marketplace.model.*;
import com.marketplace.repository.ProjectRepository;
import com.marketplace.repository.ProposalRepository;
import com.marketplace.repository.UserRepository;
import com.marketplace.util.ValidationUtil;

import java.util.List;

/**
 * Service managing bids and proposals submitted by freelancers.
 */
public class ProposalService {

    private final ProposalRepository proposalRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final CommunicationService communicationService;

    public ProposalService(ProposalRepository proposalRepository,
                           ProjectRepository projectRepository,
                           UserRepository userRepository,
                           CommunicationService communicationService) {
        this.proposalRepository = proposalRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.communicationService = communicationService;
    }

    public ProposalService() {
        this(new ProposalRepository(), new ProjectRepository(), new UserRepository(), new CommunicationService());
    }

    public Proposal submitProposal(int freelancerId, int projectId, String coverLetter,
                                  double bidAmount, int deliveryDays) {
        User freelancer = userRepository.findById(freelancerId)
                .orElseThrow(() -> new ResourceNotFoundException("Freelancer not found with ID: " + freelancerId));

        if (freelancer.getRole() != Role.FREELANCER) {
            throw new AuthorizationException("Only Freelancers can submit proposals.");
        }
        if (freelancer.isBlocked()) {
            throw new AuthorizationException("Suspended freelancers cannot submit proposals.");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + projectId));

        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new ValidationException("Cannot submit proposals to a project that is not OPEN.");
        }

        ValidationUtil.requireNonBlank(coverLetter, "Cover letter");
        ValidationUtil.validatePositive(bidAmount, "Bid amount");
        ValidationUtil.validatePositive(deliveryDays, "Delivery days");

        if (proposalRepository.findByProjectAndFreelancer(projectId, freelancerId).isPresent()) {
            throw new ValidationException("You have already submitted a proposal for this project.");
        }

        Proposal proposal = new Proposal(projectId, freelancerId, coverLetter.trim(), bidAmount, deliveryDays);
        Proposal saved = proposalRepository.save(proposal);

        // Notify client
        if (communicationService != null) {
            communicationService.sendNotification(
                project.getClientId(),
                String.format("New proposal received on '%s' from %s ($%.2f)",
                        project.getTitle(), freelancer.getFullName(), bidAmount)
            );
        }

        return saved;
    }

    public Proposal acceptProposal(int clientId, int proposalId) {
        Proposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new ResourceNotFoundException("Proposal not found with ID: " + proposalId));

        Project project = projectRepository.findById(proposal.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (project.getClientId() != clientId) {
            throw new AuthorizationException("Only the project owner can accept proposals.");
        }

        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new ValidationException("Can only hire on OPEN projects.");
        }

        // Accept this proposal
        proposalRepository.updateStatus(proposalId, ProposalStatus.ACCEPTED);

        // Reject other proposals on this project
        List<Proposal> otherProposals = proposalRepository.findByProjectId(project.getId());
        for (Proposal other : otherProposals) {
            if (other.getId() != proposalId && other.getStatus() == ProposalStatus.PENDING) {
                proposalRepository.updateStatus(other.getId(), ProposalStatus.REJECTED);
            }
        }

        // Update project status to IN_PROGRESS and assign hired freelancer
        project.setHiredFreelancerId(proposal.getFreelancerId());
        project.transitionTo(ProjectStatus.IN_PROGRESS);
        projectRepository.updateStatus(project.getId(), ProjectStatus.IN_PROGRESS, proposal.getFreelancerId());

        // Notify hired freelancer
        if (communicationService != null) {
            communicationService.sendNotification(
                proposal.getFreelancerId(),
                String.format("Congratulations! Your proposal on '%s' was accepted by the client.", project.getTitle())
            );
        }

        return proposal;
    }

    public Proposal rejectProposal(int clientId, int proposalId) {
        Proposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new ResourceNotFoundException("Proposal not found with ID: " + proposalId));

        Project project = projectRepository.findById(proposal.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (project.getClientId() != clientId) {
            throw new AuthorizationException("Only the project owner can reject proposals.");
        }

        proposalRepository.updateStatus(proposalId, ProposalStatus.REJECTED);
        proposal.setStatus(ProposalStatus.REJECTED);
        return proposal;
    }

    public List<Proposal> getProposalsForProject(int clientId, int projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (project.getClientId() != clientId) {
            User user = userRepository.findById(clientId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            if (user.getRole() != Role.ADMIN) {
                throw new AuthorizationException("You are not authorized to view proposals for this project.");
            }
        }

        return proposalRepository.findByProjectId(projectId);
    }

    public List<Proposal> getProposalsByFreelancer(int freelancerId) {
        return proposalRepository.findByFreelancerId(freelancerId);
    }
}
