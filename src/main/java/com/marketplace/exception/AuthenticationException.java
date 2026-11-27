package com.marketplace.exception;

/**
 * Thrown when credentials are invalid or user session has expired.
 */
public class AuthenticationException extends MarketplaceException {
    public AuthenticationException(String message) {
        super(message);
    }
}
