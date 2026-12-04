package com.returnsassistant.orderservice.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Read-only order APIs. Every call must give the customer's email, which must match the order. */
@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Look up a customer's orders. Read-only.")
public class OrderController {

    static final int MAX_PAGE_SIZE = 50;

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{orderNumber}")
    @Operation(summary = "Get one order with its items",
            description = "Returns 404 if the order doesn't exist or doesn't belong to the given email.")
    public OrderResponse getOrder(
            @PathVariable @Size(max = 20) String orderNumber,
            @Parameter(description = "The customer's email. Matched case-insensitively.")
            @RequestParam @NotBlank @Email String email) {
        return orderService.getOrder(orderNumber, email);
    }

    @GetMapping
    @Operation(summary = "List a customer's orders, newest first",
            description = "An unknown email returns an empty list.")
    public OrderSummaryPage listOrders(
            @Parameter(description = "The customer's email. Matched case-insensitively.")
            @RequestParam @NotBlank @Email String email,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(MAX_PAGE_SIZE) int size) {
        return orderService.listOrders(email, page, size);
    }
}
