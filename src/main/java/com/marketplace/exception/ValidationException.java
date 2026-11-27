package com.marketplace.exception;

/**
 * Thrown when client or entity input violates validation rules.
 */
public class ValidationException extends MarketplaceException {
    public ValidationException(String message) {
        super(message);
    }
}
