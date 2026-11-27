package com.marketplace.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * State machine representing project lifecycle.
 * Demonstrates state validation logic within an Enum.
 */
public enum ProjectStatus {
    OPEN,
    IN_PROGRESS,
    SUBMITTED,
    COMPLETED,
    CANCELLED;

    /**
     * Validates whether transition to next status is permitted.
     * Rules:
     * - OPEN -> IN_PROGRESS, CANCELLED
     * - IN_PROGRESS -> SUBMITTED, CANCELLED
     * - SUBMITTED -> COMPLETED, IN_PROGRESS (revisions), CANCELLED
     * - COMPLETED -> terminal
     * - CANCELLED -> terminal
     */
    public boolean canTransitionTo(ProjectStatus next) {
        if (next == null || this == next) return false;

        switch (this) {
            case OPEN:
                return next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS:
                return next == SUBMITTED || next == CANCELLED;
            case SUBMITTED:
                return next == COMPLETED || next == IN_PROGRESS || next == CANCELLED;
            case COMPLETED:
            case CANCELLED:
            default:
                return false;
        }
    }
}
