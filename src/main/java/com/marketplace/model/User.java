package com.marketplace.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Abstract base class representing a User on the platform.
 * Demonstrates:
 * - Abstraction: Abstract methods implemented differently by subclasses.
 * - Encapsulation: Private fields with validated accessors and mutators.
 * - Constructor Overloading: Multiple constructors for diverse instantiation flows.
 */
public abstract class User {
    private int id;
    private String username;
    private String passwordHash;
    private Role role;
    private String fullName;
    private String email;
    private String bio;
    private boolean blocked;
    private LocalDateTime createdAt;

    // Default constructor
    public User() {
        this.createdAt = LocalDateTime.now();
        this.blocked = false;
    }

    // Overloaded constructor with basic details
    public User(String username, String passwordHash, Role role, String fullName, String email) {
        this();
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
    }

    // Overloaded full constructor
    public User(int id, String username, String passwordHash, Role role, String fullName, 
                String email, String bio, boolean blocked, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.bio = bio;
        this.blocked = blocked;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    // Abstract methods demonstrating Polymorphism
    public abstract String getDashboardSummary();
    public abstract List<String> getPermissions();

    // Getters and Setters demonstrating Encapsulation
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return id == user.id && Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s, Email: %s)", role, fullName, username, email);
    }
}
