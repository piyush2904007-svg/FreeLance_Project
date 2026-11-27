package com.marketplace;

import com.marketplace.exception.AuthorizationException;
import com.marketplace.exception.ValidationException;
import com.marketplace.model.*;
import com.marketplace.service.EscrowService;
import com.marketplace.service.ProjectService;
import com.marketplace.service.ProposalService;
import com.marketplace.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProposalAndEscrowTest extends BaseTest {

    private UserService userService;
    private ProjectService projectService;
    private ProposalService proposalService;
    private EscrowService escrowService;

    private User client;
    private User dev1;
    private User dev2;
    private Project project;

    @BeforeEach
    void setUpData() {
        userService = new UserService();
        projectService = new ProjectService();
        proposalService = new ProposalService();
        escrowService = new EscrowService();
        client = userService.register("tech_client", "Pass12345", Role.CLIENT, "Tech Solutions Inc", "tech@client.com");
        dev1 = userService.register("dev_mark", "Pass12345", Role.FREELANCER, "Mark Vance", "mark@dev.com");
        dev2 = userService.register("dev_sarah", "Pass12345", Role.FREELANCER, "Sarah Connor", "sarah@dev.com");

        project = projectService.createProject(
                client.getId(),
                "Inventory System",
                "Full inventory management in Java",
                "Backend",
                List.of("Java", "SQLite"),
                2000.0,
                LocalDate.now().plusDays(45)
        );
    }

    @Test
    @DisplayName("Freelancer should successfully submit proposal")
    void testProposalSubmission() {
        Proposal prop = proposalService.submitProposal(
                dev1.getId(),
                project.getId(),
                "I have 5 years experience with Java desktop apps.",
                1800.0,
                14
        );

        assertNotNull(prop);
        assertTrue(prop.getId() > 0);
        assertEquals(ProposalStatus.PENDING, prop.getStatus());
        assertEquals(1800.0, prop.getBidAmount());
        assertEquals(14, prop.getDeliveryDays());
    }

    @Test
    @DisplayName("Client cannot submit proposal on projects")
    void testClientCannotSubmitProposal() {
        assertThrows(AuthorizationException.class, () ->
            proposalService.submitProposal(client.getId(), project.getId(), "Client trying to bid", 500.0, 5)
        );
    }

    @Test
    @DisplayName("Freelancer cannot submit duplicate proposal on same project")
    void testDuplicateProposalPrevention() {
        proposalService.submitProposal(dev1.getId(), project.getId(), "First bid", 1900.0, 20);
        assertThrows(ValidationException.class, () ->
            proposalService.submitProposal(dev1.getId(), project.getId(), "Second bid attempt", 1700.0, 15)
        );
    }

    @Test
    @DisplayName("Client accepting proposal hires freelancer and rejects other bids")
    void testAcceptProposalWorkflow() {
        Proposal p1 = proposalService.submitProposal(dev1.getId(), project.getId(), "Bid 1", 1800.0, 14);
        Proposal p2 = proposalService.submitProposal(dev2.getId(), project.getId(), "Bid 2", 1900.0, 12);

        // Client accepts dev1's proposal
        proposalService.acceptProposal(client.getId(), p1.getId());

        // Verify project moved to IN_PROGRESS and dev1 is hired
        Project updatedProject = projectService.getProjectById(project.getId());
        assertEquals(ProjectStatus.IN_PROGRESS, updatedProject.getStatus());
        assertEquals(dev1.getId(), updatedProject.getHiredFreelancerId());

        // Verify p1 accepted and p2 rejected
        List<Proposal> proposals = proposalService.getProposalsForProject(client.getId(), project.getId());
        for (Proposal p : proposals) {
            if (p.getId() == p1.getId()) {
                assertEquals(ProposalStatus.ACCEPTED, p.getStatus());
            } else if (p.getId() == p2.getId()) {
                assertEquals(ProposalStatus.REJECTED, p.getStatus());
            }
        }
    }

    @Test
    @DisplayName("Simulated Escrow: Create, fund and release milestone")
    void testMilestoneEscrowWorkflow() {
        Milestone m = escrowService.createMilestone(client.getId(), project.getId(), "Phase 1 - Database Schema", "Complete schema design", 500.0);
        assertEquals(MilestoneStatus.PENDING, m.getStatus());

        // Client funds milestone into escrow
        Milestone funded = escrowService.fundMilestone(client.getId(), m.getId());
        assertEquals(MilestoneStatus.FUNDED, funded.getStatus());

        // Client releases milestone payment to freelancer
        Milestone released = escrowService.releaseMilestone(client.getId(), m.getId());
        assertEquals(MilestoneStatus.RELEASED, released.getStatus());
    }

    @Test
    @DisplayName("Cannot release milestone that has not been funded")
    void testCannotReleaseUnfundedMilestone() {
        Milestone m = escrowService.createMilestone(client.getId(), project.getId(), "Phase 2", "Unfunded phase", 600.0);
        assertThrows(ValidationException.class, () ->
            escrowService.releaseMilestone(client.getId(), m.getId())
        );
    }
}
