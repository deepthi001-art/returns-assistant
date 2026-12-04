package com.returnsassistant.orderservice.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Full order, as returned by GET /api/v1/orders/{orderNumber}. Amounts are strings to keep precision. */
public record OrderResponse(
        String orderNumber,
        OrderStatus status,
        Instant placedAt,
        Instant deliveredAt,
        PaymentMethod paymentMethod,
        String currency,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal totalAmount,
        List<Item> items) {

    public record Item(
            long itemId,
            String sku,
            String productName,
            String category,
            int quantity,
            @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal unitPrice) {

        static Item from(OrderItem item) {
            return new Item(item.getId(), item.getSku(), item.getProductName(), item.getCategory(),
                    item.getQuantity(), item.getUnitPrice());
        }
    }

    static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getOrderNumber(),
                order.getStatus(),
                order.getPlacedAt(),
                order.getDeliveredAt(),
                order.getPaymentMethod(),
                order.getCurrency(),
                order.getTotalAmount(),
                order.getItems().stream().map(Item::from).toList());
    }
}
