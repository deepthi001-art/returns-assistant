package com.returnsassistant.orderservice.order;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/** Read-only access to orders. Extends the bare Repository so no save/delete methods exist. */
public interface OrderRepository extends Repository<Order, Long> {

    /**
     * Finds an order only if it belongs to the customer with this (lowercase) email,
     * fetching its items in the same query.
     */
    @Query("""
            select distinct o from Order o
            join o.customer c
            left join fetch o.items
            where o.orderNumber = :orderNumber and c.email = :email
            """)
    Optional<Order> findByOrderNumberAndCustomerEmail(@Param("orderNumber") String orderNumber,
                                                      @Param("email") String email);

    /** Lists a customer's orders. Sorting comes from the Pageable. */
    Page<Order> findByCustomerEmail(String email, Pageable pageable);
}
