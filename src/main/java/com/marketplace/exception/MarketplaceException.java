package com.marketplace.exception;

/**
 * Base custom unchecked exception for the marketplace platform.
 * Demonstrates Custom Exception Hierarchy in Java OOP.
 */
public class MarketplaceException extends RuntimeException {
    public MarketplaceException(String message) {
        super(message);
    }

    public MarketplaceException(String message, Throwable cause) {
        super(message, cause);
    }
}
