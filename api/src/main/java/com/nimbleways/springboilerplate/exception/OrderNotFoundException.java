package com.nimbleways.springboilerplate.exception;

/**
 * Exception thrown when an Order is not found in the repository
 */
public class OrderNotFoundException extends RuntimeException {
    
    public OrderNotFoundException(Long orderId) {
        super("Order not found with id: " + orderId);
    }

    public OrderNotFoundException(String message) {
        super(message);
    }
}
