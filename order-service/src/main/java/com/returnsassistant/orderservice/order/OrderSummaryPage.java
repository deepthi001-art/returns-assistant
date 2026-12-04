package com.returnsassistant.orderservice.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;

/** One page of a customer's orders, as returned by GET /api/v1/orders. Newest first. */
public record OrderSummaryPage(
        List<Summary> orders,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public record Summary(
            String orderNumber,
            OrderStatus status,
            Instant placedAt,
            String currency,
            @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal totalAmount) {

        static Summary from(Order order) {
            return new Summary(order.getOrderNumber(), order.getStatus(), order.getPlacedAt(),
                    order.getCurrency(), order.getTotalAmount());
        }
    }

    static OrderSummaryPage from(Page<Order> page) {
        return new OrderSummaryPage(
                page.getContent().stream().map(Summary::from).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
