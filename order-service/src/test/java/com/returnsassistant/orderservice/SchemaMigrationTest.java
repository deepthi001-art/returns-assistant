package com.returnsassistant.orderservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Checks that the Flyway migration creates the order schema and that its constraints
 * reject bad data. Runs against a real Postgres (Testcontainers). All data is made up.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class SchemaMigrationTest {

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void cleanTables() {
        jdbc.execute("TRUNCATE order_items, orders, customers RESTART IDENTITY CASCADE");
    }

    @Test
    void migrationCreatesOrderTables() {
        List<String> tables = jdbc.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'",
                String.class);

        assertThat(tables).contains("customers", "orders", "order_items", "flyway_schema_history");
    }

    @Test
    void acceptsAValidDeliveredOrderWithItems() {
        long customerId = insertCustomer("asha.k@example.com");
        long orderId = insertOrder(customerId, "ORD-100001", "DELIVERED",
                "2026-10-02T09:14:00Z", "2026-10-06T15:40:00Z", "UPI");

        jdbc.update("""
                INSERT INTO order_items (order_id, sku, product_name, category, quantity, unit_price)
                VALUES (?, 'SKU-7F3A21', 'Housewares item 7F3A21', 'housewares', 1, 2499.00)
                """, orderId);

        assertThat(jdbc.queryForObject(
                "SELECT currency FROM orders WHERE id = ?", String.class, orderId)).isEqualTo("INR");
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM order_items WHERE order_id = ?", Integer.class, orderId)).isEqualTo(1);
    }

    @Test
    void rejectsDuplicateEmail() {
        insertCustomer("ravi.m@example.com");

        assertThatThrownBy(() -> insertCustomer("ravi.m@example.com"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsUppercaseEmail() {
        assertThatThrownBy(() -> insertCustomer("Ravi.M@example.com"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("customers_email_lowercase");
    }

    @Test
    void rejectsUnknownStatus() {
        long customerId = insertCustomer("neha.s@example.com");

        assertThatThrownBy(() -> insertOrder(customerId, "ORD-100002", "RETURNED",
                "2026-10-02T09:14:00Z", null, "UPI"))
                .hasMessageContaining("orders_status_valid");
    }

    @Test
    void rejectsUnknownPaymentMethod() {
        long customerId = insertCustomer("neha.s@example.com");

        assertThatThrownBy(() -> insertOrder(customerId, "ORD-100003", "PLACED",
                "2026-10-02T09:14:00Z", null, "BOLETO"))
                .hasMessageContaining("orders_payment_method_valid");
    }

    @Test
    void rejectsDeliveredOrderWithoutDeliveryDate() {
        long customerId = insertCustomer("neha.s@example.com");

        assertThatThrownBy(() -> insertOrder(customerId, "ORD-100004", "DELIVERED",
                "2026-10-02T09:14:00Z", null, "CASH_ON_DELIVERY"))
                .hasMessageContaining("orders_delivered_at_matches_status");
    }

    @Test
    void rejectsDeliveryDateOnUndeliveredOrder() {
        long customerId = insertCustomer("neha.s@example.com");

        assertThatThrownBy(() -> insertOrder(customerId, "ORD-100005", "SHIPPED",
                "2026-10-02T09:14:00Z", "2026-10-06T15:40:00Z", "WALLET"))
                .hasMessageContaining("orders_delivered_at_matches_status");
    }

    @Test
    void rejectsDeliveryBeforePlacement() {
        long customerId = insertCustomer("neha.s@example.com");

        assertThatThrownBy(() -> insertOrder(customerId, "ORD-100006", "DELIVERED",
                "2026-10-06T09:14:00Z", "2026-10-02T15:40:00Z", "DEBIT_CARD"))
                .hasMessageContaining("orders_delivered_after_placed");
    }

    @Test
    void rejectsZeroQuantityAndNegativePrice() {
        long customerId = insertCustomer("neha.s@example.com");
        long orderId = insertOrder(customerId, "ORD-100007", "PLACED",
                "2026-10-02T09:14:00Z", null, "NET_BANKING");

        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO order_items (order_id, sku, product_name, category, quantity, unit_price)
                VALUES (?, 'SKU-1', 'Toys item 1', 'toys', 0, 100.00)
                """, orderId))
                .hasMessageContaining("order_items_quantity_positive");

        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO order_items (order_id, sku, product_name, category, quantity, unit_price)
                VALUES (?, 'SKU-1', 'Toys item 1', 'toys', 1, -1.00)
                """, orderId))
                .hasMessageContaining("order_items_unit_price_non_negative");
    }

    private long insertCustomer(String email) {
        return jdbc.queryForObject("""
                INSERT INTO customers (customer_ref, name, email, city)
                VALUES ('CUST-' || substr(md5(?), 1, 8), 'Test Customer', ?, 'Pune')
                RETURNING id
                """, Long.class, email, email);
    }

    private long insertOrder(long customerId, String orderNumber, String status,
                             String placedAt, String deliveredAt, String paymentMethod) {
        return jdbc.queryForObject("""
                INSERT INTO orders (order_number, customer_id, status, placed_at, delivered_at,
                                    payment_method, total_amount)
                VALUES (?, ?, ?, ?::timestamptz, ?::timestamptz, ?, 2499.00)
                RETURNING id
                """, Long.class, orderNumber, customerId, status, placedAt, deliveredAt, paymentMethod);
    }
}
