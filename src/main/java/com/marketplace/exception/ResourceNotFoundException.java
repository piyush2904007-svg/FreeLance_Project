package com.marketplace.exception;

/**
 * Thrown when an entity (User, Project, Proposal, etc.) cannot be found.
 */
public class ResourceNotFoundException extends MarketplaceException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
