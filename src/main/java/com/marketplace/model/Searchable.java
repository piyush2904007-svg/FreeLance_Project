package com.marketplace.model;

import java.util.List;

/**
 * Interface demonstrating Abstraction and Polymorphism for searchable entities.
 */
public interface Searchable {
    boolean matchesKeyword(String keyword);
    boolean matchesCategory(String category);
    boolean matchesBudget(double minBudget, double maxBudget);
    boolean matchesSkills(List<String> skills);
}
