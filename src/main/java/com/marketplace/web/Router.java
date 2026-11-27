package com.marketplace.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.marketplace.exception.*;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.json.JavalinJackson;

import java.util.Map;

/**
 * Main HTTP router and error handler configuration for Javalin.
 */
public class Router {

    public static Javalin createApp() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        Javalin app = Javalin.create(config -> {
            config.staticFiles.add(staticFiles -> {
                staticFiles.hostedPath = "/";
                staticFiles.directory = "/public";
                staticFiles.location = Location.CLASSPATH;
            });
            config.jsonMapper(new JavalinJackson(objectMapper, true));
        });

        // Controller instances
        AuthController authController = new AuthController();
        UserController userController = new UserController();
        ProjectController projectController = new ProjectController();
        ProposalController proposalController = new ProposalController();
        EscrowController escrowController = new EscrowController();
        ReviewController reviewController = new ReviewController();
        CommunicationController communicationController = new CommunicationController();
        StatsController statsController = new StatsController();

        // 1. Auth routes
        app.post("/api/auth/register", authController::register);
        app.post("/api/auth/login", authController::login);
        app.post("/api/auth/logout", authController::logout);
        app.get("/api/auth/me", authController::getCurrentUser);

        // 2. User & Profile routes
        app.get("/api/users", userController::getAllUsers);
        app.get("/api/users/{id}", userController::getUserById);
        app.put("/api/users/profile", userController::updateProfile);
        app.post("/api/users/{id}/block", userController::blockUser);
        app.post("/api/users/{id}/unblock", userController::unblockUser);

        // 3. Project routes
        app.get("/api/projects", projectController::getAll);
        app.get("/api/projects/{id}", projectController::getById);
        app.post("/api/projects", projectController::create);
        app.put("/api/projects/{id}", projectController::update);
        app.delete("/api/projects/{id}", projectController::delete);
        app.post("/api/projects/{id}/status", projectController::updateStatus);
        app.get("/api/my-projects", projectController::getMyProjects);

        // 4. Proposals routes
        app.post("/api/projects/{id}/proposals", proposalController::submitProposal);
        app.get("/api/projects/{id}/proposals", proposalController::getProjectProposals);
        app.post("/api/proposals/{id}/accept", proposalController::acceptProposal);
        app.post("/api/proposals/{id}/reject", proposalController::rejectProposal);
        app.get("/api/my-proposals", proposalController::getMyProposals);

        // 5. Escrow & Milestones routes
        app.post("/api/projects/{id}/milestones", escrowController::createMilestone);
        app.get("/api/projects/{id}/milestones", escrowController::getMilestones);
        app.post("/api/milestones/{id}/fund", escrowController::fundMilestone);
        app.post("/api/milestones/{id}/release", escrowController::releaseMilestone);

        // 6. Review routes
        app.post("/api/projects/{id}/reviews", reviewController::submitReview);
        app.get("/api/users/{id}/reviews", reviewController::getUserReviews);
        app.get("/api/projects/{id}/reviews", reviewController::getProjectReviews);

        // 7. Communication & Messaging routes
        app.post("/api/projects/{id}/messages", communicationController::sendMessage);
        app.get("/api/projects/{id}/messages", communicationController::getProjectMessages);
        app.get("/api/notifications", communicationController::getNotifications);
        app.post("/api/notifications/{id}/read", communicationController::markNotificationRead);

        // 8. Stats & Metrics
        app.get("/api/stats", statsController::getStats);

        // Global Exception Handling
        app.exception(ValidationException.class, (e, ctx) -> {
            ctx.status(400).json(Map.of("error", e.getMessage()));
        });

        app.exception(AuthenticationException.class, (e, ctx) -> {
            ctx.status(401).json(Map.of("error", e.getMessage()));
        });

        app.exception(AuthorizationException.class, (e, ctx) -> {
            ctx.status(403).json(Map.of("error", e.getMessage()));
        });

        app.exception(ResourceNotFoundException.class, (e, ctx) -> {
            ctx.status(404).json(Map.of("error", e.getMessage()));
        });

        app.exception(InvalidStatusTransitionException.class, (e, ctx) -> {
            ctx.status(409).json(Map.of("error", e.getMessage()));
        });

        app.exception(Exception.class, (e, ctx) -> {
            ctx.status(500).json(Map.of("error", "An internal error occurred: " + e.getMessage()));
        });

        return app;
    }
}
