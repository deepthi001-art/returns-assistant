package com.returnsassistant.orderservice.order;

import com.returnsassistant.orderservice.customer.Emails;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read-only order lookups, always scoped to the customer's email. */
@Service
@Transactional(readOnly = true)
public class OrderService {

    /** Newest first; order number breaks ties so paging is stable. */
    private static final Sort NEWEST_FIRST =
            Sort.by(Sort.Order.desc("placedAt"), Sort.Order.desc("orderNumber"));

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    /** Returns the order if it exists and belongs to this email; otherwise throws OrderNotFoundException. */
    public OrderResponse getOrder(String orderNumber, String email) {
        return orders.findByOrderNumberAndCustomerEmail(orderNumber, Emails.normalize(email))
                .map(OrderResponse::from)
                .orElseThrow(() -> new OrderNotFoundException(orderNumber));
    }

    /** Lists the customer's orders, newest first. An unknown email gives an empty page. */
    public OrderSummaryPage listOrders(String email, int page, int size) {
        var result = orders.findByCustomerEmail(Emails.normalize(email), PageRequest.of(page, size, NEWEST_FIRST));
        return OrderSummaryPage.from(result);
    }
}
