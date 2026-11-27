package com.marketplace.service;

import com.marketplace.model.*;
import com.marketplace.repository.MilestoneRepository;
import com.marketplace.repository.ProjectRepository;
import com.marketplace.repository.ProposalRepository;
import com.marketplace.repository.UserRepository;

import java.util.*;

/**
 * Service providing platform analytics, SDG-8 Decent Work metrics, and admin counts.
 */
public class StatisticsService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ProposalRepository proposalRepository;
    private final MilestoneRepository milestoneRepository;

    public StatisticsService(UserRepository userRepository,
                             ProjectRepository projectRepository,
                             ProposalRepository proposalRepository,
                             MilestoneRepository milestoneRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.proposalRepository = proposalRepository;
        this.milestoneRepository = milestoneRepository;
    }

    public StatisticsService() {
        this(new UserRepository(), new ProjectRepository(), new ProposalRepository(), new MilestoneRepository());
    }

    public Map<String, Object> getPlatformStatistics() {
        List<User> users = userRepository.findAll();
        List<Project> projects = projectRepository.findAll();
        List<Proposal> proposals = proposalRepository.findAll();
        List<Milestone> milestones = milestoneRepository.findAll();

        long clientCount = users.stream().filter(u -> u.getRole() == Role.CLIENT).count();
        long freelancerCount = users.stream().filter(u -> u.getRole() == Role.FREELANCER).count();
        long blockedCount = users.stream().filter(User::isBlocked).count();

        long openProjects = projects.stream().filter(p -> p.getStatus() == ProjectStatus.OPEN).count();
        long inProgressProjects = projects.stream().filter(p -> p.getStatus() == ProjectStatus.IN_PROGRESS).count();
        long completedProjects = projects.stream().filter(p -> p.getStatus() == ProjectStatus.COMPLETED).count();
        long cancelledProjects = projects.stream().filter(p -> p.getStatus() == ProjectStatus.CANCELLED).count();

        double totalBudget = projects.stream().mapToDouble(Project::getBudget).sum();
        double totalEscrowReleased = milestones.stream()
                .filter(m -> m.getStatus() == MilestoneStatus.RELEASED)
                .mapToDouble(Milestone::getAmount)
                .sum();

        // Skill frequency map
        Map<String, Integer> skillCount = new HashMap<>();
        for (Project p : projects) {
            for (String s : p.getSkillsRequired()) {
                skillCount.put(s, skillCount.getOrDefault(s, 0) + 1);
            }
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", users.size());
        stats.put("clientCount", clientCount);
        stats.put("freelancerCount", freelancerCount);
        stats.put("blockedCount", blockedCount);

        stats.put("totalProjects", projects.size());
        stats.put("openProjects", openProjects);
        stats.put("inProgressProjects", inProgressProjects);
        stats.put("completedProjects", completedProjects);
        stats.put("cancelledProjects", cancelledProjects);

        stats.put("totalProposals", proposals.size());
        stats.put("totalBudgetVolume", totalBudget);
        stats.put("totalEscrowDisbursed", totalEscrowReleased);
        stats.put("topSkills", skillCount);

        // SDG 8 Impact metric: economic livelihood opportunities delivered
        stats.put("sdg8ImpactScore", completedProjects * 100 + totalEscrowReleased);

        return stats;
    }
}
