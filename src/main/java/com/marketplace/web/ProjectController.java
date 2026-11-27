package com.marketplace.web;

import com.marketplace.model.*;
import com.marketplace.security.SessionManager;
import com.marketplace.service.ProjectService;
import com.marketplace.util.SkillMatchUtil;
import io.javalin.http.Context;

import java.time.LocalDate;
import java.util.*;

/**
 * REST controller for project operations.
 */
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    public ProjectController() {
        this(new ProjectService());
    }

    public void getAll(Context ctx) {
        String q = ctx.queryParam("q");
        String category = ctx.queryParam("category");
        String minB = ctx.queryParam("minBudget");
        String maxB = ctx.queryParam("maxBudget");
        String statusStr = ctx.queryParam("status");

        Double minBudget = minB != null && !minB.isBlank() ? Double.parseDouble(minB) : null;
        Double maxBudget = maxB != null && !maxB.isBlank() ? Double.parseDouble(maxB) : null;
        ProjectStatus status = statusStr != null && !statusStr.isBlank() ? ProjectStatus.valueOf(statusStr.toUpperCase()) : null;

        List<String> devSkills = null;
        String token = SessionManager.extractToken(ctx);
        Optional<User> currentUser = SessionManager.getUser(token);
        if (currentUser.isPresent() && currentUser.get() instanceof Freelancer f) {
            devSkills = f.getSkills();
        }

        List<Project> results = projectService.searchProjects(q, category, minBudget, maxBudget, status, devSkills);
        
        // Enrich with skill match score if currentUser is Freelancer
        List<Map<String, Object>> response = new ArrayList<>();
        for (Project p : results) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", p.getId());
            map.put("clientId", p.getClientId());
            map.put("clientName", p.getClientName());
            map.put("title", p.getTitle());
            map.put("description", p.getDescription());
            map.put("category", p.getCategory());
            map.put("skillsRequired", p.getSkillsRequired());
            map.put("budget", p.getBudget());
            map.put("deadline", p.getDeadline().toString());
            map.put("status", p.getStatus().name());
            map.put("hiredFreelancerId", p.getHiredFreelancerId());
            map.put("hiredFreelancerName", p.getHiredFreelancerName());
            map.put("createdAt", p.getCreatedAt().toString());

            if (devSkills != null) {
                map.put("skillMatchScore", SkillMatchUtil.calculateMatchPercentage(p.getSkillsRequired(), devSkills));
            } else {
                map.put("skillMatchScore", 0.0);
            }
            response.add(map);
        }

        ctx.json(response);
    }

    public void getById(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        Project p = projectService.getProjectById(id);
        ctx.json(p);
    }

    public void create(Context ctx) {
        User user = SessionManager.requireRole(ctx, Role.CLIENT);
        Map<String, Object> body = ctx.bodyAsClass(Map.class);

        String title = (String) body.get("title");
        String description = (String) body.get("description");
        String category = (String) body.get("category");
        double budget = Double.parseDouble(body.get("budget").toString());
        LocalDate deadline = LocalDate.parse(body.get("deadline").toString());

        List<String> skills = new ArrayList<>();
        if (body.get("skills") instanceof List<?> list) {
            for (Object item : list) skills.add(item.toString());
        } else if (body.get("skills") instanceof String s) {
            Arrays.stream(s.split(",")).map(String::trim).filter(it -> !it.isEmpty()).forEach(skills::add);
        }

        Project created = projectService.createProject(user.getId(), title, description, category, skills, budget, deadline);
        ctx.status(201).json(created);
    }

    public void update(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        Map<String, Object> body = ctx.bodyAsClass(Map.class);

        String title = (String) body.get("title");
        String description = (String) body.get("description");
        String category = (String) body.get("category");
        double budget = Double.parseDouble(body.get("budget").toString());
        LocalDate deadline = LocalDate.parse(body.get("deadline").toString());

        List<String> skills = new ArrayList<>();
        if (body.get("skills") instanceof List<?> list) {
            for (Object item : list) skills.add(item.toString());
        } else if (body.get("skills") instanceof String s) {
            Arrays.stream(s.split(",")).map(String::trim).filter(it -> !it.isEmpty()).forEach(skills::add);
        }

        Project updated = projectService.updateProject(user.getId(), projectId, title, description, category, skills, budget, deadline);
        ctx.json(updated);
    }

    public void delete(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        projectService.deleteProject(user.getId(), projectId);
        ctx.json(Map.of("message", "Project deleted successfully"));
    }

    public void updateStatus(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        int projectId = Integer.parseInt(ctx.pathParam("id"));
        Map<String, String> body = ctx.bodyAsClass(Map.class);
        ProjectStatus nextStatus = ProjectStatus.valueOf(body.get("status").toUpperCase());

        Project updated = projectService.updateStatus(user.getId(), projectId, nextStatus);
        ctx.json(updated);
    }

    public void getMyProjects(Context ctx) {
        User user = SessionManager.requireUser(ctx);
        if (user.getRole() == Role.CLIENT) {
            ctx.json(projectService.getClientProjects(user.getId()));
        } else if (user.getRole() == Role.FREELANCER) {
            ctx.json(projectService.getFreelancerProjects(user.getId()));
        } else {
            ctx.json(projectService.getAllProjects());
        }
    }
}
