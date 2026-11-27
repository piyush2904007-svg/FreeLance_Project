package com.marketplace.util;

import com.marketplace.model.*;
import com.marketplace.service.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Seeds demo initial data for immediate viva demonstration and testing.
 * Designed to be idempotent: skips seeding if ANY user already exists.
 */
public class DataSeeder {

    public static void seedIfEmpty() {
        try {
            UserService userService = new UserService();
            List<User> existingUsers = userService.getAllUsers();

            // Check specifically for the demo admin account to detect partial seeding
            boolean adminExists = existingUsers.stream()
                    .anyMatch(u -> "admin".equals(u.getUsername()));
            boolean clientExists = existingUsers.stream()
                    .anyMatch(u -> "client_tech".equals(u.getUsername()));

            if (adminExists && clientExists) {
                System.out.println("[DataSeeder] Demo data already present, skipping seed.");
                return;
            }

            if (!existingUsers.isEmpty()) {
                // Partial data: some users exist but not demo accounts - seed them anyway
                System.out.println("[DataSeeder] Partial data detected. Seeding missing demo accounts...");
            } else {
                System.out.println("[DataSeeder] Fresh database detected. Seeding demo data...");
            }

            seed(userService);

        } catch (Exception e) {
            System.err.println("[DataSeeder] WARNING: Failed to seed data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seed(UserService userService) {
        // ── 1. Users ──────────────────────────────────────────────────────────
        User admin = getOrCreate(userService, "admin", () ->
                userService.register("admin", "Admin123!", Role.ADMIN, "System Administrator", "admin@marketplace.local"));

        User client1 = getOrCreate(userService, "client_tech", () ->
                userService.register("client_tech", "Client123!", Role.CLIENT, "Nexus Software Corp", "nexus@client.local"));

        User client2 = getOrCreate(userService, "client_eco", () ->
                userService.register("client_eco", "Client123!", Role.CLIENT, "EcoGreen Solutions", "contact@ecogreen.org"));

        User dev1 = getOrCreate(userService, "dev_arjun", () ->
                userService.register("dev_arjun", "DevPass123!", Role.FREELANCER, "Arjun Sharma", "arjun@freelance.local"));

        User dev2 = getOrCreate(userService, "dev_priya", () ->
                userService.register("dev_priya", "DevPass123!", Role.FREELANCER, "Priya Patel", "priya@freelance.local"));

        User dev3 = getOrCreate(userService, "dev_alex", () ->
                userService.register("dev_alex", "DevPass123!", Role.FREELANCER, "Alex Morgan", "alex@freelance.local"));

        // Freelancer profiles
        safeRun(() -> userService.updateProfile(dev1.getId(), null, null,
                "Senior Full-Stack Engineer with 6+ years in Java, Spring, React, and SQLite.", 45.0,
                "Java, SQLite, Spring, REST API, HTML", "https://github.com/arjun-dev"));
        safeRun(() -> userService.updateProfile(dev2.getId(), null, null,
                "Mobile & Cloud Specialist passionate about SDG-8 sustainable employment tech.", 50.0,
                "Java, Android, Python, Cloud, Docker", "https://priyapatel.dev"));
        safeRun(() -> userService.updateProfile(dev3.getId(), null, null,
                "UI/UX Designer and Frontend Developer creating intuitive user interfaces.", 35.0,
                "Figma, CSS, JavaScript, HTML, React", "https://alexdesigns.portfolio"));

        // ── 2. Projects ───────────────────────────────────────────────────────
        ProjectService projectService = new ProjectService();

        Project p1 = safeCreate(() -> projectService.createProject(
                client1.getId(),
                "Sustainable Energy Dashboard (SDG-7 & 8)",
                "Develop an interactive real-time monitoring dashboard for renewable energy microgrids. Needs clean Java backend and SQLite database.",
                "Software Development",
                List.of("Java", "SQLite", "REST API", "HTML"),
                2200.0,
                LocalDate.now().plusDays(25)));

        Project p2 = safeCreate(() -> projectService.createProject(
                client2.getId(),
                "Farmer Agri-Market Mobile App",
                "Mobile platform connecting smallholder farmers directly to local buyers, promoting fair wages and economic growth.",
                "Mobile Development",
                List.of("Java", "Android", "Cloud"),
                3500.0,
                LocalDate.now().plusDays(40)));

        Project p3 = safeCreate(() -> projectService.createProject(
                client1.getId(),
                "Corporate Website Redesign",
                "Responsive website overhaul focusing on accessibility and fast load times.",
                "Design & Frontend",
                List.of("HTML", "CSS", "JavaScript", "Figma"),
                1200.0,
                LocalDate.now().plusDays(10)));

        if (p1 == null || p2 == null || p3 == null) {
            System.err.println("[DataSeeder] Project creation failed, skipping further seeding.");
            return;
        }

        // ── 3. Proposals ──────────────────────────────────────────────────────
        ProposalService proposalService = new ProposalService();

        // Proposals on P1
        safeRun(() -> proposalService.submitProposal(dev1.getId(), p1.getId(),
                "I have delivered 8 similar data analytics and dashboard platforms in Java. Ready to start immediately.", 2000.0, 14));
        safeRun(() -> proposalService.submitProposal(dev2.getId(), p1.getId(),
                "Extensive background in scalable REST services and SQLite data pipelines.", 2150.0, 18));

        // Proposal on P2 (Accepted → hires dev2)
        Proposal propP2 = safeCreate(() -> proposalService.submitProposal(dev2.getId(), p2.getId(),
                "I specialize in native Android apps for rural connectivity and offline-first SQLite sync.", 3300.0, 30));
        if (propP2 != null) {
            safeRun(() -> proposalService.acceptProposal(client2.getId(), propP2.getId()));
        }

        // Proposal on P3 (Accepted → hires dev3, then finishes)
        Proposal propP3 = safeCreate(() -> proposalService.submitProposal(dev3.getId(), p3.getId(),
                "UI/UX expert ready to transform your brand identity with pixel-perfect responsive layouts.", 1200.0, 10));
        if (propP3 != null) {
            safeRun(() -> proposalService.acceptProposal(client1.getId(), propP3.getId()));
            safeRun(() -> projectService.updateStatus(dev3.getId(), p3.getId(), ProjectStatus.SUBMITTED));
            safeRun(() -> projectService.updateStatus(client1.getId(), p3.getId(), ProjectStatus.COMPLETED));
        }

        // ── 4. Milestones & Escrow ────────────────────────────────────────────
        EscrowService escrowService = new EscrowService();

        Milestone m1 = safeCreate(() -> escrowService.createMilestone(client2.getId(), p2.getId(),
                "Milestone 1: Wireframes & Architecture", "Approved UI flow and SQLite DB schema", 1000.0));
        if (m1 != null) {
            safeRun(() -> escrowService.fundMilestone(client2.getId(), m1.getId()));
            safeRun(() -> escrowService.releaseMilestone(client2.getId(), m1.getId()));
        }

        Milestone m2 = safeCreate(() -> escrowService.createMilestone(client2.getId(), p2.getId(),
                "Milestone 2: Core Trading Engine", "Implementation of order book and farmer catalog", 1500.0));
        if (m2 != null) {
            safeRun(() -> escrowService.fundMilestone(client2.getId(), m2.getId()));
        }

        safeRun(() -> escrowService.createMilestone(client2.getId(), p2.getId(),
                "Milestone 3: Final Deployment & Testing", "QA and Play Store submission", 800.0));

        // ── 5. Reviews ────────────────────────────────────────────────────────
        ReviewService reviewService = new ReviewService();
        safeRun(() -> reviewService.submitReview(client1.getId(), p3.getId(), 5,
                "Alex did an extraordinary job on our redesign. Clean CSS, beautiful aesthetics!"));
        safeRun(() -> reviewService.submitReview(dev3.getId(), p3.getId(), 5,
                "Fantastic client with prompt feedback and prompt milestone approvals."));

        // ── 6. Messages ───────────────────────────────────────────────────────
        CommunicationService commService = new CommunicationService();
        safeRun(() -> commService.sendMessage(client2.getId(), p2.getId(),
                "Hi Priya! Excited to kick off the Agri-Market project. I've funded Milestone 2."));
        safeRun(() -> commService.sendMessage(dev2.getId(), p2.getId(),
                "Thank you! I've started the SQLite sync engine and will push a progress build this Friday."));

        System.out.println("[DataSeeder] Demo data seeded successfully! ✅");
        System.out.println("[DataSeeder]   admin / Admin123!");
        System.out.println("[DataSeeder]   client_tech / Client123!");
        System.out.println("[DataSeeder]   dev_arjun / DevPass123!");
    }

    /** Returns existing user if found, otherwise creates via factory. */
    private static User getOrCreate(UserService us, String username, java.util.function.Supplier<User> factory) {
        return us.getAllUsers().stream()
                .filter(u -> username.equals(u.getUsername()))
                .findFirst()
                .orElseGet(() -> {
                    try { return factory.get(); }
                    catch (Exception e) {
                        System.err.println("[DataSeeder] Could not create user '" + username + "': " + e.getMessage());
                        return null;
                    }
                });
    }

    /** Runs a Runnable, swallowing any exception with a warning. */
    private static void safeRun(Runnable r) {
        try { r.run(); }
        catch (Exception e) { System.err.println("[DataSeeder] Step skipped: " + e.getMessage()); }
    }

    /** Calls a Supplier, returning null on exception. */
    private static <T> T safeCreate(java.util.function.Supplier<T> s) {
        try { return s.get(); }
        catch (Exception e) {
            System.err.println("[DataSeeder] Create skipped: " + e.getMessage());
            return null;
        }
    }
}
