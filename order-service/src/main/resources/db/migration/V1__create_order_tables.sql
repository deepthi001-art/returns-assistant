-- Order service schema: customers, orders and order items.
-- See docs/order-service-plan.md. Enums are stored as text with CHECK constraints.

CREATE TABLE customers (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_ref  VARCHAR(20)  NOT NULL UNIQUE,
    name          VARCHAR(120) NOT NULL,
    email         VARCHAR(254) NOT NULL UNIQUE,
    country       CHAR(2)      NOT NULL DEFAULT 'IN',
    city          VARCHAR(80)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),

    -- Emails are stored lowercase, so the case-insensitive lookup is a plain equality match.
    CONSTRAINT customers_email_lowercase CHECK (email = lower(email)),
    CONSTRAINT customers_country_iso     CHECK (country ~ '^[A-Z]{2}$')
);

CREATE TABLE orders (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_number    VARCHAR(20)   NOT NULL UNIQUE,
    customer_id     BIGINT        NOT NULL REFERENCES customers (id),
    status          VARCHAR(20)   NOT NULL,
    placed_at       TIMESTAMPTZ   NOT NULL,
    delivered_at    TIMESTAMPTZ,
    payment_method  VARCHAR(20)   NOT NULL,
    currency        CHAR(3)       NOT NULL DEFAULT 'INR',
    total_amount    NUMERIC(12,2) NOT NULL,
    source_ref      VARCHAR(64),

    CONSTRAINT orders_status_valid CHECK (status IN ('PLACED', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    CONSTRAINT orders_payment_method_valid CHECK (payment_method IN
        ('UPI', 'CREDIT_CARD', 'DEBIT_CARD', 'NET_BANKING', 'WALLET', 'CASH_ON_DELIVERY')),
    CONSTRAINT orders_currency_iso CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT orders_total_non_negative CHECK (total_amount >= 0),
    -- A delivery date exists exactly when the order is delivered, and never before it was placed.
    CONSTRAINT orders_delivered_at_matches_status CHECK ((status = 'DELIVERED') = (delivered_at IS NOT NULL)),
    CONSTRAINT orders_delivered_after_placed CHECK (delivered_at IS NULL OR delivered_at >= placed_at)
);

-- Supports "list a customer's orders, newest first".
CREATE INDEX orders_customer_placed_idx ON orders (customer_id, placed_at DESC);

CREATE TABLE order_items (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id      BIGINT        NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    sku           VARCHAR(40)   NOT NULL,
    product_name  VARCHAR(200)  NOT NULL,
    category      VARCHAR(80)   NOT NULL,
    quantity      INTEGER       NOT NULL,
    unit_price    NUMERIC(12,2) NOT NULL,

    CONSTRAINT order_items_quantity_positive    CHECK (quantity > 0),
    CONSTRAINT order_items_unit_price_non_negative CHECK (unit_price >= 0)
);

CREATE INDEX order_items_order_idx ON order_items (order_id);
