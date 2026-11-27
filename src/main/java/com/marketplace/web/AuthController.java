package com.marketplace.web;

import com.marketplace.model.Role;
import com.marketplace.model.User;
import com.marketplace.security.SessionManager;
import com.marketplace.service.UserService;
import io.javalin.http.Context;

import java.util.Map;

/**
 * REST controller for Authentication and session management.
 */
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    public AuthController() {
        this(new UserService());
    }

    public void register(Context ctx) {
        Map<String, String> body = ctx.bodyAsClass(Map.class);
        String username = body.get("username");
        String password = body.get("password");
        String roleStr = body.get("role");
        String fullName = body.get("fullName");
        String email = body.get("email");

        Role role = Role.fromString(roleStr);
        User user = userService.register(username, password, role, fullName, email);
        String token = SessionManager.createSession(user);

        ctx.cookie("session_token", token);
        ctx.status(201).json(Map.of(
            "message", "Registration successful",
            "token", token,
            "user", user
        ));
    }

    public void login(Context ctx) {
        Map<String, String> body = ctx.bodyAsClass(Map.class);
        String username = body.get("username");
        String password = body.get("password");

        User user = userService.authenticate(username, password);
        String token = SessionManager.createSession(user);

        ctx.cookie("session_token", token);
        ctx.json(Map.of(
            "message", "Login successful",
            "token", token,
            "user", user
        ));
    }

    public void logout(Context ctx) {
        String token = SessionManager.extractToken(ctx);
        SessionManager.invalidate(token);
        ctx.removeCookie("session_token");
        ctx.json(Map.of("message", "Logged out successfully"));
    }

    public void getCurrentUser(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        // Refresh latest user entity from db
        User fresh = userService.getUserById(user.getId());
        SessionManager.updateSessionUser(fresh);

        ctx.json(Map.of(
            "user", fresh,
            "summary", fresh.getDashboardSummary(),
            "permissions", fresh.getPermissions()
        ));
    }
}
