package com.marketplace.model;

/**
 * Interface demonstrating Abstraction for entities capable of receiving notifications.
 */
public interface Notifiable {
    void notifyUser(String message);
}
