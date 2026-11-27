package com.marketplace.exception;

/**
 * Thrown when an illegal state machine transition is attempted on an entity.
 */
public class InvalidStatusTransitionException extends MarketplaceException {
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
