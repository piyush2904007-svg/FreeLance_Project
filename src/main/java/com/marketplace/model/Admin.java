package com.marketplace.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Concrete subclass representing a System Administrator.
 * Demonstrates Inheritance and Method Overriding.
 */
public class Admin extends User {

    public Admin() {
        super();
        setRole(Role.ADMIN);
    }

    public Admin(String username, String passwordHash, String fullName, String email) {
        super(username, passwordHash, Role.ADMIN, fullName, email);
    }

    public Admin(int id, String username, String passwordHash, String fullName,
                 String email, String bio, boolean blocked, LocalDateTime createdAt) {
        super(id, username, passwordHash, Role.ADMIN, fullName, email, bio, blocked, createdAt);
    }

    @Override
    public String getDashboardSummary() {
        return "System Admin Console: " + getFullName() + " | Full Administrative Access";
    }

    @Override
    public List<String> getPermissions() {
        return List.of(
            "USER_MANAGE",
            "USER_BLOCK",
            "USER_UNBLOCK",
            "PROJECT_MODERATE",
            "PLATFORM_STATISTICS",
            "SYSTEM_SETTINGS"
        );
    }
}
