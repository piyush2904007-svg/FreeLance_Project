package com.marketplace.web;

import com.marketplace.model.Milestone;
import com.marketplace.model.Role;
import com.marketplace.model.User;
import com.marketplace.security.SessionManager;
import com.marketplace.service.EscrowService;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

/**
 * REST controller for escrow ledger and milestone payouts.
 */
public class EscrowController {

    private final EscrowService escrowService;

    public EscrowController(EscrowService escrowService) {
        this.escrowService = escrowService;
    }

    public EscrowController() {
        this(new EscrowService());
    }

    public void createMilestone(Context ctx) {
        User user = SessionManager.requireRole(ctx, Role.CLIENT);
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        Map<String, Object> body = ctx.bodyAsClass(Map.class);

        String title = (String) body.get("title");
        String description = (String) body.get("description");
        double amount = Double.parseDouble(body.get("amount").toString());

        Milestone m = escrowService.createMilestone(user.getId(), projectId, title, description, amount);
        ctx.status(201).json(m);
    }

    public void getMilestones(Context ctx) {
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        List<Milestone> list = escrowService.getProjectMilestones(projectId);
        ctx.json(list);
    }

    public void fundMilestone(Context ctx) {
        User user = SessionManager.requireRole(ctx, Role.CLIENT);
        int milestoneId = Integer.parseInt(ctx.pathParam("id"));
        Milestone m = escrowService.fundMilestone(user.getId(), milestoneId);
        ctx.json(Map.of("message", "Milestone funded into escrow", "milestone", m));
    }

    public void releaseMilestone(Context ctx) {
        User user = SessionManager.requireRole(ctx, Role.CLIENT);
        int milestoneId = Integer.parseInt(ctx.pathParam("id"));
        Milestone m = escrowService.releaseMilestone(user.getId(), milestoneId);
        ctx.json(Map.of("message", "Escrow funds released to freelancer", "milestone", m));
    }
}
