package com.returnsassistant.orderservice.order;

/** Order lifecycle status. Must match the orders_status_valid constraint in the schema. */
public enum OrderStatus {
    PLACED,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
