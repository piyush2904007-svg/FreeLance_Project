package com.marketplace;

import com.marketplace.exception.AuthenticationException;
import com.marketplace.exception.AuthorizationException;
import com.marketplace.exception.ValidationException;
import com.marketplace.model.*;
import com.marketplace.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserAndSecurityTest extends BaseTest {

    private UserService userService;

    @org.junit.jupiter.api.BeforeEach
    public void setUpServices() {
        userService = new UserService();
    }

    @Test
    @DisplayName("Should successfully register a client and hash password")
    void testSuccessfulClientRegistration() {
        User user = userService.register("alice_client", "SecurePass123", Role.CLIENT, "Alice Smith", "alice@example.com");

        assertNotNull(user);
        assertTrue(user.getId() > 0);
        assertEquals(Role.CLIENT, user.getRole());
        assertEquals("alice_client", user.getUsername());
        assertNotEquals("SecurePass123", user.getPasswordHash(), "Password must be hashed");
        assertTrue(user.getPasswordHash().startsWith("$2a$"), "Password hash must be BCrypt");
    }

    @Test
    @DisplayName("Should reject registration with invalid email")
    void testInvalidEmailRegistration() {
        assertThrows(ValidationException.class, () ->
            userService.register("bob123", "password123", Role.FREELANCER, "Bob Jones", "invalid-email")
        );
    }

    @Test
    @DisplayName("Should reject registration with short password")
    void testShortPasswordRegistration() {
        assertThrows(ValidationException.class, () ->
            userService.register("charlie", "123", Role.FREELANCER, "Charlie Brown", "charlie@test.com")
        );
    }

    @Test
    @DisplayName("Should reject duplicate username registration")
    void testDuplicateUsernameRegistration() {
        userService.register("unique_user", "password123", Role.CLIENT, "User One", "user1@example.com");
        assertThrows(ValidationException.class, () ->
            userService.register("unique_user", "differentPass", Role.FREELANCER, "User Two", "user2@example.com")
        );
    }

    @Test
    @DisplayName("Should successfully authenticate valid credentials")
    void testSuccessfulAuthentication() {
        userService.register("auth_user", "MyPassword!", Role.FREELANCER, "Auth User", "auth@example.com");
        User user = userService.authenticate("auth_user", "MyPassword!");
        assertNotNull(user);
        assertEquals("auth_user", user.getUsername());
    }

    @Test
    @DisplayName("Should fail authentication on wrong password")
    void testFailedAuthenticationWrongPassword() {
        userService.register("wrong_pass_user", "CorrectPass", Role.CLIENT, "Test", "wp@example.com");
        assertThrows(AuthenticationException.class, () ->
            userService.authenticate("wrong_pass_user", "WrongPassword")
        );
    }

    @Test
    @DisplayName("Should prevent login for blocked users")
    void testBlockedUserLoginRejection() {
        User admin = userService.register("admin_hero", "AdminSecret123", Role.ADMIN, "Super Admin", "admin@corp.com");
        User client = userService.register("bad_client", "ClientSecret123", Role.CLIENT, "Bad Guy", "bad@client.com");

        // Admin blocks client
        userService.setUserBlockedStatus(admin.getId(), client.getId(), true);

        // Client authentication should be refused
        assertThrows(AuthorizationException.class, () ->
            userService.authenticate("bad_client", "ClientSecret123")
        );
    }

    @Test
    @DisplayName("Should prevent admin from blocking their own account")
    void testAdminSelfBlockRejection() {
        User admin = userService.register("admin_safe", "AdminSecret123", Role.ADMIN, "Self Admin", "self@corp.com");
        assertThrows(ValidationException.class, () ->
            userService.setUserBlockedStatus(admin.getId(), admin.getId(), true)
        );
    }

    @Test
    @DisplayName("Demonstrate Polymorphism: Subclasses generate distinct summaries and permissions")
    void testUserPolymorphism() {
        User client = new Client(1, "c1", "hash", "Client Name", "c@c.com", "Bio", false, null, 3);
        User freelancer = new Freelancer(2, "f1", "hash", "Dev Name", "f@f.com", "Bio", false, null, 50.0, null, "", 4.8, 10);
        User admin = new Admin(3, "a1", "hash", "Admin Name", "a@a.com", "Bio", false, null);

        assertTrue(client.getDashboardSummary().contains("Client Portal"));
        assertTrue(freelancer.getDashboardSummary().contains("Freelancer Profile"));
        assertTrue(admin.getDashboardSummary().contains("System Admin Console"));

        assertTrue(client.getPermissions().contains("PROJECT_CREATE"));
        assertTrue(freelancer.getPermissions().contains("PROPOSAL_SUBMIT"));
        assertTrue(admin.getPermissions().contains("USER_BLOCK"));
    }
}
