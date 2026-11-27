package com.marketplace.web;

import com.marketplace.model.Role;
import com.marketplace.model.User;
import com.marketplace.security.SessionManager;
import com.marketplace.service.UserService;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

/**
 * REST controller for user profiles and admin user management.
 */
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public UserController() {
        this(new UserService());
    }

    public void getAllUsers(Context ctx) {
        SessionManager.requireRole(ctx, Role.ADMIN);
        List<User> list = userService.getAllUsers();
        ctx.json(list);
    }

    public void getUserById(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        User user = userService.getUserById(id);
        ctx.json(user);
    }

    public void updateProfile(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        Map<String, Object> body = ctx.bodyAsClass(Map.class);

        String fullName = (String) body.get("fullName");
        String email = (String) body.get("email");
        String bio = (String) body.get("bio");
        Double hourlyRate = body.get("hourlyRate") != null ? Double.parseDouble(body.get("hourlyRate").toString()) : null;
        String skills = (String) body.get("skills");
        String portfolioUrl = (String) body.get("portfolioUrl");

        User updated = userService.updateProfile(user.getId(), fullName, email, bio, hourlyRate, skills, portfolioUrl);
        SessionManager.updateSessionUser(updated);
        ctx.json(updated);
    }

    public void blockUser(Context ctx) {
        User admin = SessionManager.requireRole(ctx, Role.ADMIN);
        int targetId = Integer.parseInt(ctx.pathParam("id"));
        userService.setUserBlockedStatus(admin.getId(), targetId, true);
        ctx.json(Map.of("message", "User account blocked successfully"));
    }

    public void unblockUser(Context ctx) {
        User admin = SessionManager.requireRole(ctx, Role.ADMIN);
        int targetId = Integer.parseInt(ctx.pathParam("id"));
        userService.setUserBlockedStatus(admin.getId(), targetId, false);
        ctx.json(Map.of("message", "User account unblocked successfully"));
    }
}
