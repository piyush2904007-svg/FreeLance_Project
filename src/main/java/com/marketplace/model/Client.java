package com.marketplace.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Concrete subclass representing a Project Owner / Client.
 * Demonstrates:
 * - Inheritance: Extends User.
 * - Method Overriding: Overrides getDashboardSummary() and getPermissions().
 */
public class Client extends User {
    private int postedProjectsCount;

    public Client() {
        super();
        setRole(Role.CLIENT);
    }

    public Client(String username, String passwordHash, String fullName, String email) {
        super(username, passwordHash, Role.CLIENT, fullName, email);
    }

    public Client(int id, String username, String passwordHash, String fullName, 
                  String email, String bio, boolean blocked, LocalDateTime createdAt, int postedProjectsCount) {
        super(id, username, passwordHash, Role.CLIENT, fullName, email, bio, blocked, createdAt);
        this.postedProjectsCount = postedProjectsCount;
    }

    public int getPostedProjectsCount() {
        return postedProjectsCount;
    }

    public void setPostedProjectsCount(int postedProjectsCount) {
        this.postedProjectsCount = postedProjectsCount;
    }

    @Override
    public String getDashboardSummary() {
        return String.format("Client Portal: %s | Active Projects Posted: %d", getFullName(), postedProjectsCount);
    }

    @Override
    public List<String> getPermissions() {
        return List.of(
            "PROJECT_CREATE",
            "PROJECT_EDIT",
            "PROJECT_DELETE",
            "PROPOSAL_VIEW",
            "PROPOSAL_ACCEPT",
            "PROPOSAL_REJECT",
            "MILESTONE_MANAGE",
            "REVIEW_SUBMIT"
        );
    }
}
