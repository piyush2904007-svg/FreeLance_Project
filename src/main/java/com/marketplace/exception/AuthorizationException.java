package com.marketplace.exception;

/**
 * Thrown when a user attempts an action not permitted for their role or ownership.
 */
public class AuthorizationException extends MarketplaceException {
    public AuthorizationException(String message) {
        super(message);
    }
}
