package com.returnsassistant.orderservice.order;

/**
 * Thrown when an order doesn't exist or doesn't belong to the given email.
 * Both cases are deliberately the same, so callers can't learn which order numbers exist.
 */
public class OrderNotFoundException extends RuntimeException {

    private final String orderNumber;

    public OrderNotFoundException(String orderNumber) {
        super("Order not found: " + orderNumber);
        this.orderNumber = orderNumber;
    }

    public String getOrderNumber() {
        return orderNumber;
    }
}
