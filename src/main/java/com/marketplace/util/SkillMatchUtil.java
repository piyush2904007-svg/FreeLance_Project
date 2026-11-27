package com.marketplace.util;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Utility for computing skill-match score between project requirements and freelancer capabilities.
 * Demonstrates Collections, Sets, and mathematical scoring.
 */
public final class SkillMatchUtil {

    private SkillMatchUtil() {}

    /**
     * Calculates the percentage match (0.0 to 100.0) of required skills present in freelancer's skills.
     */
    public static double calculateMatchPercentage(List<String> requiredSkills, List<String> freelancerSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            return 100.0; // No requirements = 100% match
        }
        if (freelancerSkills == null || freelancerSkills.isEmpty()) {
            return 0.0;
        }

        Set<String> normalizedFreelancer = new HashSet<>();
        for (String s : freelancerSkills) {
            if (s != null && !s.isBlank()) {
                normalizedFreelancer.add(s.trim().toLowerCase());
            }
        }

        long matchedCount = 0;
        for (String req : requiredSkills) {
            if (req != null && !req.isBlank() && normalizedFreelancer.contains(req.trim().toLowerCase())) {
                matchedCount++;
            }
        }

        return Math.round(((double) matchedCount / requiredSkills.size()) * 100.0);
    }
}
