package com.marketplace.web;

import com.marketplace.model.Proposal;
import com.marketplace.model.Role;
import com.marketplace.model.User;
import com.marketplace.security.SessionManager;
import com.marketplace.service.ProposalService;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

/**
 * REST controller for proposal and bidding operations.
 */
public class ProposalController {

    private final ProposalService proposalService;

    public ProposalController(ProposalService proposalService) {
        this.proposalService = proposalService;
    }

    public ProposalController() {
        this(new ProposalService());
    }

    public void submitProposal(Context ctx) {
        User user = SessionManager.requireRole(ctx, Role.FREELANCER);
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        Map<String, Object> body = ctx.bodyAsClass(Map.class);

        String coverLetter = (String) body.get("coverLetter");
        double bidAmount = Double.parseDouble(body.get("bidAmount").toString());
        int deliveryDays = Integer.parseInt(body.get("deliveryDays").toString());

        Proposal p = proposalService.submitProposal(user.getId(), projectId, coverLetter, bidAmount, deliveryDays);
        ctx.status(201).json(p);
    }

    public void getProjectProposals(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        List<Proposal> list = proposalService.getProposalsForProject(user.getId(), projectId);
        ctx.json(list);
    }

    public void acceptProposal(Context ctx) {
        User user = SessionManager.requireRole(ctx, Role.CLIENT);
        int proposalId = Integer.parseInt(ctx.pathParam("id"));
        Proposal p = proposalService.acceptProposal(user.getId(), proposalId);
        ctx.json(Map.of(
            "message", "Proposal accepted and freelancer hired successfully!",
            "proposal", p
        ));
    }

    public void rejectProposal(Context ctx) {
        User user = SessionManager.requireRole(ctx, Role.CLIENT);
        int proposalId = Integer.parseInt(ctx.pathParam("id"));
        Proposal p = proposalService.rejectProposal(user.getId(), proposalId);
        ctx.json(Map.of(
            "message", "Proposal rejected.",
            "proposal", p
        ));
    }

    public void getMyProposals(Context ctx) {
        User user = SessionManager.requireRole(ctx, Role.FREELANCER);
        ctx.json(proposalService.getProposalsByFreelancer(user.getId()));
    }
}
