package com.marketplace.app;

import com.marketplace.model.*;
import com.marketplace.service.*;
import com.marketplace.util.DataSeeder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Interactive Command-Line Interface (CLI) mode for Viva evaluation and testing.
 */
public class CliRunner {

    private final UserService userService = new UserService();
    private final ProjectService projectService = new ProjectService();
    private final ProposalService proposalService = new ProposalService();
    private final EscrowService escrowService = new EscrowService();
    private final ReviewService reviewService = new ReviewService();
    private final StatisticsService statisticsService = new StatisticsService();
    private final Scanner scanner = new Scanner(System.in);

    private User currentUser = null;

    public void run() {
        DataSeeder.seedIfEmpty();

        System.out.println("==================================================================");
        System.out.println("   FREELANCE PROJECT MARKETPLACE PLATFORM (SDG-8 / OOP IN JAVA)   ");
        System.out.println("==================================================================");

        boolean running = true;
        while (running) {
            if (currentUser == null) {
                showGuestMenu();
                int choice = readIntChoice();
                switch (choice) {
                    case 1 -> handleLogin();
                    case 2 -> handleRegister();
                    case 3 -> handleBrowseProjects();
                    case 4 -> handleViewStats();
                    case 0 -> {
                        System.out.println("Exiting CLI. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } else {
                showUserMenu();
                int choice = readIntChoice();
                switch (choice) {
                    case 1 -> handleBrowseProjects();
                    case 2 -> {
                        if (currentUser.getRole() == Role.CLIENT) handlePostProject();
                        else if (currentUser.getRole() == Role.FREELANCER) handleSubmitProposal();
                        else handleAdminManageUsers();
                    }
                    case 3 -> {
                        if (currentUser.getRole() == Role.CLIENT) handleReviewProposals();
                        else if (currentUser.getRole() == Role.FREELANCER) handleMyProposals();
                        else handleViewStats();
                    }
                    case 4 -> {
                        if (currentUser.getRole() == Role.CLIENT) handleManageMilestones();
                        else if (currentUser.getRole() == Role.FREELANCER) handleUpdateProfile();
                        else handleModerateProjects();
                    }
                    case 5 -> handleCompleteAndReview();
                    case 6 -> handleViewProfile();
                    case 0 -> {
                        System.out.println("Logged out: " + currentUser.getUsername());
                        currentUser = null;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            }
        }
    }

    private void showGuestMenu() {
        System.out.println("\n--- MAIN MENU (Guest) ---");
        System.out.println("1. Login (Demo accounts: client_tech / dev_arjun / admin, pass: see docs)");
        System.out.println("2. Register New User (Client / Freelancer)");
        System.out.println("3. Browse & Search Projects");
        System.out.println("4. View SDG-8 Platform Impact Statistics");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    private void showUserMenu() {
        System.out.println("\n--- DASHBOARD: " + currentUser.getFullName() + " (" + currentUser.getRole() + ") ---");
        System.out.println("Summary: " + currentUser.getDashboardSummary());
        System.out.println("1. Browse Projects (with Skill-Match ranking)");

        if (currentUser.getRole() == Role.CLIENT) {
            System.out.println("2. Post New Project");
            System.out.println("3. Review Received Proposals & Hire");
            System.out.println("4. Manage Milestones & Escrow Funds");
        } else if (currentUser.getRole() == Role.FREELANCER) {
            System.out.println("2. Submit Proposal on a Project");
            System.out.println("3. View My Submitted Proposals");
            System.out.println("4. Edit Skills & Hourly Rate Profile");
        } else {
            System.out.println("2. Manage Users (Block / Unblock)");
            System.out.println("3. View Platform Analytics & SDG-8 Metrics");
            System.out.println("4. Delete Inappropriate Projects");
        }

        System.out.println("5. Complete Project & Submit 2-Way Review");
        System.out.println("6. View Full User Profile");
        System.out.println("0. Logout");
        System.out.print("Enter choice: ");
    }

    private void handleLogin() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        try {
            currentUser = userService.authenticate(username, password);
            System.out.println(">> Login successful! Welcome " + currentUser.getFullName());
        } catch (Exception e) {
            System.out.println(">> Login failed: " + e.getMessage());
        }
    }

    private void handleRegister() {
        System.out.print("Enter desired username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password (min 6 chars): ");
        String password = scanner.nextLine().trim();
        System.out.print("Enter role (1: CLIENT, 2: FREELANCER): ");
        int roleChoice = readIntChoice();
        Role role = roleChoice == 1 ? Role.CLIENT : Role.FREELANCER;
        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();

        try {
            currentUser = userService.register(username, password, role, fullName, email);
            System.out.println(">> Registration successful! Logged in as " + currentUser.getFullName());
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void handleBrowseProjects() {
        System.out.print("Keyword search (leave blank for all): ");
        String keyword = scanner.nextLine().trim();
        List<String> devSkills = (currentUser instanceof Freelancer f) ? f.getSkills() : null;

        List<Project> list = projectService.searchProjects(keyword.isEmpty() ? null : keyword, null, null, null, null, devSkills);
        System.out.println("\n--- FOUND " + list.size() + " PROJECTS ---");
        for (Project p : list) {
            System.out.printf("[ID: %d] %s | Budget: $%.2f | Status: %s | Client: %s\n",
                    p.getId(), p.getTitle(), p.getBudget(), p.getStatus(), p.getClientName());
            System.out.println("       Required Skills: " + p.getSkillsAsCsv());
            if (devSkills != null) {
                System.out.printf("       Skill-Match Score: %.0f%%\n",
                        com.marketplace.util.SkillMatchUtil.calculateMatchPercentage(p.getSkillsRequired(), devSkills));
            }
        }
    }

    private void handlePostProject() {
        System.out.print("Project Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Category: ");
        String category = scanner.nextLine().trim();
        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();
        System.out.print("Required Skills (comma-separated, e.g. Java, SQLite): ");
        String skillsStr = scanner.nextLine().trim();
        System.out.print("Budget ($): ");
        double budget = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Delivery in days from today: ");
        int days = Integer.parseInt(scanner.nextLine().trim());

        List<String> skills = Arrays.stream(skillsStr.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        try {
            Project p = projectService.createProject(currentUser.getId(), title, desc, category, skills, budget, LocalDate.now().plusDays(days));
            System.out.println(">> Project posted successfully! ID: " + p.getId());
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void handleSubmitProposal() {
        System.out.print("Enter Project ID to bid on: ");
        int projId = readIntChoice();
        System.out.print("Bid Amount ($): ");
        double bid = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Estimated delivery days: ");
        int days = readIntChoice();
        System.out.print("Cover letter: ");
        String cover = scanner.nextLine().trim();

        try {
            Proposal p = proposalService.submitProposal(currentUser.getId(), projId, cover, bid, days);
            System.out.println(">> Proposal submitted! ID: " + p.getId());
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void handleReviewProposals() {
        System.out.print("Enter your Project ID to view proposals: ");
        int projId = readIntChoice();
        try {
            List<Proposal> proposals = proposalService.getProposalsForProject(currentUser.getId(), projId);
            if (proposals.isEmpty()) {
                System.out.println("No proposals received yet.");
                return;
            }
            System.out.println("\n--- PROPOSALS FOR PROJECT #" + projId + " ---");
            for (Proposal p : proposals) {
                System.out.printf("[ID: %d] Freelancer: %s (Rating: %.1f) | Bid: $%.2f | %d days | Status: %s\n",
                        p.getId(), p.getFreelancerName(), p.getFreelancerRating(), p.getBidAmount(), p.getDeliveryDays(), p.getStatus());
                System.out.println("       Cover Letter: " + p.getCoverLetter());
            }

            System.out.print("Enter Proposal ID to ACCEPT (or 0 to cancel): ");
            int acceptId = readIntChoice();
            if (acceptId > 0) {
                proposalService.acceptProposal(currentUser.getId(), acceptId);
                System.out.println(">> Freelancer hired successfully! Project is now IN_PROGRESS.");
            }
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void handleMyProposals() {
        List<Proposal> list = proposalService.getProposalsByFreelancer(currentUser.getId());
        System.out.println("\n--- MY PROPOSALS (" + list.size() + ") ---");
        for (Proposal p : list) {
            System.out.printf("Project: %s | Bid: $%.2f | Delivery: %d days | Status: %s\n",
                    p.getProjectTitle(), p.getBidAmount(), p.getDeliveryDays(), p.getStatus());
        }
    }

    private void handleManageMilestones() {
        System.out.print("Enter Project ID: ");
        int projId = readIntChoice();
        List<Milestone> list = escrowService.getProjectMilestones(projId);
        System.out.println("\n--- ESCROW MILESTONES ---");
        for (Milestone m : list) {
            System.out.printf("[ID: %d] %s | Amount: $%.2f | Status: %s\n", m.getId(), m.getTitle(), m.getAmount(), m.getStatus());
        }
        System.out.println("Actions: 1. Add Milestone  2. Fund Milestone  3. Release Payment  0. Back");
        int act = readIntChoice();
        try {
            if (act == 1) {
                System.out.print("Title: ");
                String title = scanner.nextLine().trim();
                System.out.print("Amount ($): ");
                double amt = Double.parseDouble(scanner.nextLine().trim());
                escrowService.createMilestone(currentUser.getId(), projId, title, "", amt);
                System.out.println(">> Milestone created!");
            } else if (act == 2) {
                System.out.print("Enter Milestone ID to Fund into Escrow: ");
                int mid = readIntChoice();
                escrowService.fundMilestone(currentUser.getId(), mid);
                System.out.println(">> Milestone funded into escrow.");
            } else if (act == 3) {
                System.out.print("Enter Milestone ID to Release to Freelancer: ");
                int mid = readIntChoice();
                escrowService.releaseMilestone(currentUser.getId(), mid);
                System.out.println(">> Escrow released to freelancer.");
            }
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void handleUpdateProfile() {
        if (!(currentUser instanceof Freelancer f)) return;
        System.out.print("Enter new skills CSV (current: " + f.getSkillsAsCsv() + "): ");
        String skills = scanner.nextLine().trim();
        System.out.print("Enter hourly rate (current: $" + f.getHourlyRate() + "): ");
        double rate = Double.parseDouble(scanner.nextLine().trim());
        try {
            userService.updateProfile(f.getId(), null, null, null, rate, skills, null);
            currentUser = userService.getUserById(f.getId());
            System.out.println(">> Profile updated successfully!");
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void handleCompleteAndReview() {
        System.out.print("Enter Project ID: ");
        int projId = readIntChoice();
        try {
            Project p = projectService.getProjectById(projId);
            if (p.getStatus() == ProjectStatus.IN_PROGRESS && currentUser.getId() == p.getHiredFreelancerId()) {
                projectService.updateStatus(currentUser.getId(), projId, ProjectStatus.SUBMITTED);
                System.out.println(">> Work submitted to client for approval.");
            } else if (p.getStatus() == ProjectStatus.SUBMITTED && currentUser.getId() == p.getClientId()) {
                projectService.updateStatus(currentUser.getId(), projId, ProjectStatus.COMPLETED);
                System.out.println(">> Project approved and COMPLETED!");
            }

            if (p.getStatus() == ProjectStatus.COMPLETED) {
                System.out.print("Enter Rating (1-5): ");
                int rating = readIntChoice();
                System.out.print("Feedback comment: ");
                String comment = scanner.nextLine().trim();
                reviewService.submitReview(currentUser.getId(), projId, rating, comment);
                System.out.println(">> Review and rating recorded!");
            }
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void handleAdminManageUsers() {
        List<User> users = userService.getAllUsers();
        System.out.println("\n--- ALL PLATFORM USERS ---");
        for (User u : users) {
            System.out.printf("[ID: %d] %s (%s) | Role: %s | Blocked: %b\n",
                    u.getId(), u.getFullName(), u.getUsername(), u.getRole(), u.isBlocked());
        }
        System.out.print("Enter User ID to toggle block/unblock (0 to cancel): ");
        int uid = readIntChoice();
        if (uid > 0) {
            User target = userService.getUserById(uid);
            userService.setUserBlockedStatus(currentUser.getId(), uid, !target.isBlocked());
            System.out.println(">> User blocked status toggled to: " + !target.isBlocked());
        }
    }

    private void handleModerateProjects() {
        List<Project> list = projectService.getAllProjects();
        for (Project p : list) {
            System.out.printf("[ID: %d] %s (Client: %s, Status: %s)\n", p.getId(), p.getTitle(), p.getClientName(), p.getStatus());
        }
        System.out.print("Enter Project ID to delete (0 to cancel): ");
        int pid = readIntChoice();
        if (pid > 0) {
            projectService.deleteProject(currentUser.getId(), pid);
            System.out.println(">> Project deleted by administrator.");
        }
    }

    private void handleViewStats() {
        Map<String, Object> stats = statisticsService.getPlatformStatistics();
        System.out.println("\n==================================================");
        System.out.println("     SDG-8 DECENT WORK & ECONOMIC GROWTH METRICS  ");
        System.out.println("==================================================");
        stats.forEach((k, v) -> System.out.printf("%-26s : %s\n", k, v));
    }

    private void handleViewProfile() {
        System.out.println("\n--- USER PROFILE ---");
        System.out.println("ID: " + currentUser.getId());
        System.out.println("Name: " + currentUser.getFullName());
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("Role: " + currentUser.getRole());
        System.out.println("Bio: " + currentUser.getBio());
        System.out.println("Permissions: " + currentUser.getPermissions());
        if (currentUser instanceof Freelancer f) {
            System.out.println("Skills: " + f.getSkillsAsCsv());
            System.out.println("Hourly Rate: $" + f.getHourlyRate() + "/hr");
            System.out.printf("Average Rating: %.1f★ (%d reviews)\n", f.getAverageRating(), f.getReviewCount());
        }
    }

    private int readIntChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            return -1;
        }
    }
}
