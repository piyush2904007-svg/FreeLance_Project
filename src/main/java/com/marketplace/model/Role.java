package com.marketplace.model;

/**
 * Enumeration representing user roles in the marketplace.
 * Demonstrates Java Enum usage with role-based attributes.
 */
public enum Role {
    CLIENT("Client", "Can post projects, evaluate proposals, hire freelancers, and release payments."),
    FREELANCER("Freelancer", "Can search projects, submit bids, track milestones, and earn reviews."),
    ADMIN("Administrator", "Can manage users, moderate projects, and view platform metrics.");

    private final String displayName;
    private final String description;

    Role(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public static Role fromString(String roleStr) {
        if (roleStr == null) return null;
        for (Role r : values()) {
            if (r.name().equalsIgnoreCase(roleStr.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + roleStr);
    }
}
