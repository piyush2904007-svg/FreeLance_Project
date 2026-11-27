package com.marketplace;

import com.marketplace.exception.AuthorizationException;
import com.marketplace.exception.InvalidStatusTransitionException;
import com.marketplace.exception.ValidationException;
import com.marketplace.model.*;
import com.marketplace.service.ProjectService;
import com.marketplace.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProjectLifecycleTest extends BaseTest {

    private UserService userService;
    private ProjectService projectService;

    private User client;
    private User freelancer;
    private User admin;

    @BeforeEach
    void setUpUsers() {
        userService = new UserService();
        projectService = new ProjectService();
        client = userService.register("client_test", "Pass12345", Role.CLIENT, "Test Client", "client@t.com");
        freelancer = userService.register("dev_test", "Pass12345", Role.FREELANCER, "Test Dev", "dev@t.com");
        admin = userService.register("admin_test", "Pass12345", Role.ADMIN, "Test Admin", "admin@t.com");
    }

    @Test
    @DisplayName("Should successfully create a project by client")
    void testProjectCreation() {
        Project p = projectService.createProject(
                client.getId(),
                "E-Commerce Storefront",
                "Build modern e-commerce using Java and React",
                "Web Development",
                List.of("Java", "SQLite", "HTML"),
                1500.0,
                LocalDate.now().plusDays(30)
        );

        assertNotNull(p);
        assertTrue(p.getId() > 0);
        assertEquals(ProjectStatus.OPEN, p.getStatus());
        assertEquals(3, p.getSkillsRequired().size());
    }

    @Test
    @DisplayName("Should reject project creation by freelancer")
    void testFreelancerCannotCreateProject() {
        assertThrows(AuthorizationException.class, () ->
            projectService.createProject(
                freelancer.getId(),
                "Unauthorized project",
                "Desc",
                "Design",
                List.of("Figma"),
                500.0,
                LocalDate.now().plusDays(10)
            )
        );
    }

    @Test
    @DisplayName("Should reject project with past deadline")
    void testPastDeadlineRejection() {
        assertThrows(ValidationException.class, () ->
            projectService.createProject(
                client.getId(),
                "Project with past deadline",
                "Description",
                "Mobile",
                List.of("Android"),
                800.0,
                LocalDate.now().minusDays(1)
            )
        );
    }

    @Test
    @DisplayName("Should enforce valid project status lifecycle transitions")
    void testValidStatusLifecycle() {
        Project p = projectService.createProject(
                client.getId(),
                "Lifecycle Test",
                "Testing status transitions",
                "Backend",
                List.of("Java"),
                1000.0,
                LocalDate.now().plusDays(20)
        );

        // Manually simulate hiring freelancer to allow transitions
        p.setHiredFreelancerId(freelancer.getId());
        p.transitionTo(ProjectStatus.IN_PROGRESS);
        assertEquals(ProjectStatus.IN_PROGRESS, p.getStatus());

        // Freelancer submits work
        p.transitionTo(ProjectStatus.SUBMITTED);
        assertEquals(ProjectStatus.SUBMITTED, p.getStatus());

        // Client approves and completes
        p.transitionTo(ProjectStatus.COMPLETED);
        assertEquals(ProjectStatus.COMPLETED, p.getStatus());
    }

    @Test
    @DisplayName("Should reject illegal state transitions")
    void testInvalidStatusTransitions() {
        Project p = new Project();
        p.setStatus(ProjectStatus.OPEN);

        // Cannot skip directly from OPEN to COMPLETED
        assertFalse(p.getStatus().canTransitionTo(ProjectStatus.COMPLETED));
        assertThrows(InvalidStatusTransitionException.class, () ->
            p.transitionTo(ProjectStatus.COMPLETED)
        );

        // Completed project cannot transition to any status
        p.setStatus(ProjectStatus.COMPLETED);
        assertFalse(p.getStatus().canTransitionTo(ProjectStatus.OPEN));
        assertFalse(p.getStatus().canTransitionTo(ProjectStatus.IN_PROGRESS));
        assertThrows(InvalidStatusTransitionException.class, () ->
            p.transitionTo(ProjectStatus.OPEN)
        );
    }

    @Test
    @DisplayName("Should search and filter projects using Searchable methods")
    void testProjectSearchAndFiltering() {
        projectService.createProject(client.getId(), "Spring Boot API", "Develop REST API", "Backend", List.of("Java", "Spring"), 1200.0, LocalDate.now().plusDays(15));
        projectService.createProject(client.getId(), "Mobile UI Design", "Figma wireframes", "Design", List.of("Figma"), 400.0, LocalDate.now().plusDays(10));
        projectService.createProject(client.getId(), "Python Data Analysis", "Pandas and charts", "Data", List.of("Python"), 900.0, LocalDate.now().plusDays(25));

        // Keyword filter
        List<Project> apiResults = projectService.searchProjects("api", null, null, null, ProjectStatus.OPEN, null);
        assertEquals(1, apiResults.size());
        assertEquals("Spring Boot API", apiResults.get(0).getTitle());

        // Category filter
        List<Project> designResults = projectService.searchProjects(null, "Design", null, null, null, null);
        assertEquals(1, designResults.size());

        // Budget filter (500 to 1500)
        List<Project> budgetResults = projectService.searchProjects(null, null, 500.0, 1500.0, null, null);
        assertEquals(2, budgetResults.size());
    }

    @Test
    @DisplayName("Admin can delete any project, but unauthorized users cannot")
    void testAdminProjectModeration() {
        Project p = projectService.createProject(client.getId(), "Spam Project", "Inappropriate content", "Spam", List.of("None"), 100.0, LocalDate.now().plusDays(5));

        // Freelancer cannot delete
        assertThrows(AuthorizationException.class, () ->
            projectService.deleteProject(freelancer.getId(), p.getId())
        );

        // Admin can delete
        projectService.deleteProject(admin.getId(), p.getId());
        assertEquals(0, projectService.getClientProjects(client.getId()).size());
    }
}
