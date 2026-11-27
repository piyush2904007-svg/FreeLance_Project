package com.marketplace.security;

import com.marketplace.exception.AuthenticationException;
import com.marketplace.exception.AuthorizationException;
import com.marketplace.model.Role;
import com.marketplace.model.User;
import io.javalin.http.Context;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory thread-safe session manager handling token generation and user lookup.
 */
public class SessionManager {

    private static final Map<String, User> SESSIONS = new ConcurrentHashMap<>();

    public static String createSession(User user) {
        String token = UUID.randomUUID().toString();
        SESSIONS.put(token, user);
        return token;
    }

    public static Optional<User> getUser(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        return Optional.ofNullable(SESSIONS.get(token.trim()));
    }

    public static void invalidate(String token) {
        if (token != null) {
            SESSIONS.remove(token.trim());
        }
    }

    public static void updateSessionUser(User updatedUser) {
        for (Map.Entry<String, User> entry : SESSIONS.entrySet()) {
            if (entry.getValue().getId() == updatedUser.getId()) {
                entry.setValue(updatedUser);
            }
        }
    }

    public static String extractToken(Context ctx) {
        String authHeader = ctx.header("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        String sessionHeader = ctx.header("X-Session-Token");
        if (sessionHeader != null && !sessionHeader.isBlank()) {
            return sessionHeader.trim();
        }
        return ctx.cookie("session_token");
    }

    public static User requireUser(Context ctx) {
        String token = extractToken(ctx);
        return getUser(token).orElseThrow(() -> 
            new AuthenticationException("Authentication required. Please log in.")
        );
    }

    public static User requireRole(Context ctx, Role expectedRole) {
        User user = requireUser(ctx);
        if (user.getRole() != expectedRole && user.getRole() != Role.ADMIN) {
            throw new AuthorizationException("Access denied. Role required: " + expectedRole);
        }
        return user;
    }
}
