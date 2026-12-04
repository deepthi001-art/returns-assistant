package com.returnsassistant.orderservice.order;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.returnsassistant.orderservice.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * End-to-end API tests: HTTP -> controller -> service -> real Postgres (Testcontainers).
 * All customers and orders are made up.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class OrderApiTest {

    private static final String ASHA = "asha.k@example.com";
    private static final String RAVI = "ravi.m@example.com";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void seed() {
        jdbc.execute("TRUNCATE order_items, orders, customers RESTART IDENTITY CASCADE");

        long asha = customer("CUST-0001", "Asha Kulkarni", ASHA, "Pune");
        long ravi = customer("CUST-0002", "Ravi Menon", RAVI, "Kochi");

        long delivered = order("ORD-100001", asha, "DELIVERED", "2026-10-02T09:14:00Z", "2026-10-06T15:40:00Z",
                "UPI", "3298.00");
        item(delivered, "SKU-7F3A21", "Housewares item 7F3A21", "housewares", 1, "2499.00");
        item(delivered, "SKU-1B2C3D", "Toys item 1B2C3D", "toys", 1, "799.00");

        long shipped = order("ORD-100002", asha, "SHIPPED", "2026-11-10T11:00:00Z", null,
                "CASH_ON_DELIVERY", "1299.00");
        item(shipped, "SKU-AA0001", "Bed bath table item AA0001", "bed_bath_table", 1, "1299.00");

        order("ORD-100003", asha, "PLACED", "2026-11-20T08:30:00Z", null, "CREDIT_CARD", "450.00");

        long ravisOrder = order("ORD-200001", ravi, "DELIVERED", "2026-09-01T10:00:00Z", "2026-09-04T12:00:00Z",
                "NET_BANKING", "999.00");
        item(ravisOrder, "SKU-BB0001", "Sports leisure item BB0001", "sports_leisure", 1, "999.00");
    }

    @Nested
    class GetOrder {

        @Test
        void returnsOrderWithItems() throws Exception {
            mvc.perform(get("/api/v1/orders/ORD-100001").param("email", ASHA))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.orderNumber").value("ORD-100001"))
                    .andExpect(jsonPath("$.status").value("DELIVERED"))
                    .andExpect(jsonPath("$.placedAt").value("2026-10-02T09:14:00Z"))
                    .andExpect(jsonPath("$.deliveredAt").value("2026-10-06T15:40:00Z"))
                    .andExpect(jsonPath("$.paymentMethod").value("UPI"))
                    .andExpect(jsonPath("$.currency").value("INR"))
                    .andExpect(jsonPath("$.totalAmount").value("3298.00"))
                    .andExpect(jsonPath("$.items[*].sku").value(contains("SKU-7F3A21", "SKU-1B2C3D")))
                    .andExpect(jsonPath("$.items[0].productName").value("Housewares item 7F3A21"))
                    .andExpect(jsonPath("$.items[0].category").value("housewares"))
                    .andExpect(jsonPath("$.items[0].quantity").value(1))
                    .andExpect(jsonPath("$.items[0].unitPrice").value("2499.00"));
        }

        @Test
        void doesNotExposeCustomerOrSourceFields() throws Exception {
            mvc.perform(get("/api/v1/orders/ORD-100001").param("email", ASHA))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.customer").doesNotExist())
                    .andExpect(jsonPath("$.email").doesNotExist())
                    .andExpect(jsonPath("$.sourceRef").doesNotExist())
                    .andExpect(jsonPath("$.id").doesNotExist());
        }

        @Test
        void undeliveredOrderHasNullDeliveredAt() throws Exception {
            mvc.perform(get("/api/v1/orders/ORD-100002").param("email", ASHA))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("SHIPPED"))
                    .andExpect(jsonPath("$.deliveredAt").value(nullValue()));
        }

        @Test
        void orderWithoutItemsReturnsEmptyList() throws Exception {
            mvc.perform(get("/api/v1/orders/ORD-100003").param("email", ASHA))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").isEmpty());
        }

        @Test
        void matchesEmailCaseInsensitively() throws Exception {
            mvc.perform(get("/api/v1/orders/ORD-100001").param("email", "Asha.K@Example.COM"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.orderNumber").value("ORD-100001"));
        }

        @Test
        void emailWithSurroundingSpacesIsBadRequest() throws Exception {
            mvc.perform(get("/api/v1/orders/ORD-100001").param("email", "  asha.k@example.com "))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        }

        @Test
        void wrongEmailGivesSameNotFoundAsUnknownOrder() throws Exception {
            // Ravi asking for Asha's order
            mvc.perform(get("/api/v1/orders/ORD-100001").param("email", RAVI))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.title").value("Order not found"))
                    .andExpect(jsonPath("$.detail").value("No order with this number was found for this email."));

            // An order number that doesn't exist at all
            mvc.perform(get("/api/v1/orders/ORD-999999").param("email", ASHA))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.title").value("Order not found"))
                    .andExpect(jsonPath("$.detail").value("No order with this number was found for this email."));
        }

        @Test
        void missingEmailIsBadRequestNamingTheParameter() throws Exception {
            mvc.perform(get("/api/v1/orders/ORD-100001"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Invalid request: email is required."))
                    .andExpect(jsonPath("$.errors[0].parameter").value("email"))
                    .andExpect(jsonPath("$.errors[0].message").value("is required"));
        }

        @Test
        void invalidEmailIsBadRequestWithoutEchoingTheValue() throws Exception {
            mvc.perform(get("/api/v1/orders/ORD-100001").param("email", "asha.k-at-example.com"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.errors[0].parameter").value("email"))
                    .andExpect(jsonPath("$.detail").value(containsString("email")))
                    .andExpect(content().string(not(containsString("asha.k-at-example.com"))));
        }

        @Test
        void overlongOrderNumberIsBadRequest() throws Exception {
            mvc.perform(get("/api/v1/orders/" + "X".repeat(21)).param("email", ASHA))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        }
    }

    @Nested
    class ListOrders {

        @Test
        void listsOnlyThisCustomersOrdersNewestFirst() throws Exception {
            mvc.perform(get("/api/v1/orders").param("email", ASHA))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.orders[*].orderNumber")
                            .value(contains("ORD-100003", "ORD-100002", "ORD-100001")))
                    .andExpect(jsonPath("$.orders[0].status").value("PLACED"))
                    .andExpect(jsonPath("$.orders[0].placedAt").value("2026-11-20T08:30:00Z"))
                    .andExpect(jsonPath("$.orders[0].currency").value("INR"))
                    .andExpect(jsonPath("$.orders[0].totalAmount").value("450.00"))
                    .andExpect(jsonPath("$.page").value(0))
                    .andExpect(jsonPath("$.size").value(20))
                    .andExpect(jsonPath("$.totalElements").value(3))
                    .andExpect(jsonPath("$.totalPages").value(1));
        }

        @Test
        void pagesThroughOrders() throws Exception {
            mvc.perform(get("/api/v1/orders").param("email", ASHA).param("page", "0").param("size", "2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.orders[*].orderNumber").value(contains("ORD-100003", "ORD-100002")))
                    .andExpect(jsonPath("$.totalElements").value(3))
                    .andExpect(jsonPath("$.totalPages").value(2));

            mvc.perform(get("/api/v1/orders").param("email", ASHA).param("page", "1").param("size", "2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.orders[*].orderNumber").value(contains("ORD-100001")));
        }

        @Test
        void matchesEmailCaseInsensitively() throws Exception {
            mvc.perform(get("/api/v1/orders").param("email", "RAVI.M@EXAMPLE.COM"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.orders[*].orderNumber").value(contains("ORD-200001")));
        }

        @Test
        void unknownEmailGivesEmptyList() throws Exception {
            mvc.perform(get("/api/v1/orders").param("email", "nobody@example.com"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.orders").isEmpty())
                    .andExpect(jsonPath("$.totalElements").value(0));
        }

        @Test
        void pageSizeAboveFiftyIsBadRequestNamingTheRule() throws Exception {
            mvc.perform(get("/api/v1/orders").param("email", ASHA).param("size", "51"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Invalid request: size must be less than or equal to 50."))
                    .andExpect(jsonPath("$.errors[0].parameter").value("size"))
                    .andExpect(jsonPath("$.errors[0].message").value("must be less than or equal to 50"));
        }

        @Test
        void nonNumericPageSizeIsBadRequestWithoutEchoingTheValue() throws Exception {
            mvc.perform(get("/api/v1/orders").param("email", ASHA).param("size", "lots"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Invalid request: size must be of type int."))
                    .andExpect(content().string(not(containsString("lots"))));
        }

        @Test
        void reportsEveryInvalidParameter() throws Exception {
            mvc.perform(get("/api/v1/orders").param("email", ASHA).param("page", "-1").param("size", "0"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[*].parameter").value(containsInAnyOrder("page", "size")));
        }

        @Test
        void pageSizeOfFiftyIsAllowed() throws Exception {
            mvc.perform(get("/api/v1/orders").param("email", ASHA).param("size", "50"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(50));
        }

        @Test
        void zeroPageSizeAndNegativePageAreBadRequest() throws Exception {
            mvc.perform(get("/api/v1/orders").param("email", ASHA).param("size", "0"))
                    .andExpect(status().isBadRequest());
            mvc.perform(get("/api/v1/orders").param("email", ASHA).param("page", "-1"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void missingEmailIsBadRequest() throws Exception {
            mvc.perform(get("/api/v1/orders"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        }
    }

    private long customer(String ref, String name, String email, String city) {
        return jdbc.queryForObject(
                "INSERT INTO customers (customer_ref, name, email, city) VALUES (?, ?, ?, ?) RETURNING id",
                Long.class, ref, name, email, city);
    }

    private long order(String number, long customerId, String status, String placedAt, String deliveredAt,
                       String paymentMethod, String total) {
        return jdbc.queryForObject("""
                INSERT INTO orders (order_number, customer_id, status, placed_at, delivered_at,
                                    payment_method, total_amount, source_ref)
                VALUES (?, ?, ?, ?::timestamptz, ?::timestamptz, ?, ?::numeric, 'olist-test-ref')
                RETURNING id
                """, Long.class, number, customerId, status, placedAt, deliveredAt, paymentMethod, total);
    }

    private void item(long orderId, String sku, String name, String category, int quantity, String unitPrice) {
        jdbc.update("""
                INSERT INTO order_items (order_id, sku, product_name, category, quantity, unit_price)
                VALUES (?, ?, ?, ?, ?, ?::numeric)
                """, orderId, sku, name, category, quantity, unitPrice);
    }
}
