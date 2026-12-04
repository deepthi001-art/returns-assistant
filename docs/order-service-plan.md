# Order service plan

**Status:** plan, no code yet.
**Last updated:** 2026-12-04

## Purpose

The order service plays the shop's existing order system. For now the shop is **India-only**: Indian customers, Indian payment methods, prices in INR. Other countries may come later. Later, the AI returns assistant will call this service to look up orders.

**In scope:** reading orders, customers and order items.

**Out of scope** (will live in a separate **return service**):

- Return eligibility checks
- Return policies (return windows, category rules, payment-method rules)
- Creating or tracking returns

The order service still stores the facts a return service will need: `delivered_at`, each item's `category`, and the order's `payment_method`.

## Stack

Java 21, Spring Boot, Maven, Postgres (in Docker via `docker-compose`).

## 1. APIs

All endpoints are under `/api/v1`. They return JSON and report errors in the standard `ProblemDetail` format (`application/problem+json`). Every endpoint is read-only.

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/orders/{orderNumber}?email=` | One order: header, status, dates, payment method, currency, total and items. |
| `GET` | `/orders?email=&page=&size=` | A customer's orders, newest first: number, date, status, total and currency. Paged, with a maximum page size of 50. |
| `GET` | `/actuator/health` | Health check for Docker. |

**Identity check:** the request's `email` must match the order's customer (case-insensitive). If the email doesn't match, or the order doesn't exist, the service returns the same `404`, so callers can't learn which order numbers exist.

### Example: `GET /api/v1/orders/ORD-100234?email=asha.k@example.com`

```json
{
  "orderNumber": "ORD-100234",
  "status": "DELIVERED",
  "placedAt": "2026-10-02T09:14:00Z",
  "deliveredAt": "2026-10-06T15:40:00Z",
  "paymentMethod": "UPI",
  "currency": "INR",
  "totalAmount": "2499.00",
  "items": [
    { "itemId": 1, "sku": "SKU-7F3A21", "productName": "Housewares item 7F3A21",
      "category": "housewares", "quantity": 1, "unitPrice": "2499.00" }
  ]
}
```

Amounts are sent as strings so no precision is lost.

### Errors

Errors use `application/problem+json`. A 400 names each bad parameter and the rule it broke, in `detail` and in an `errors` list. It never repeats the submitted value, so emails can't leak into responses or logs.

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Invalid request: size must be less than or equal to 50.",
  "errors": [{ "parameter": "size", "message": "must be less than or equal to 50" }]
}
```

### API docs

The OpenAPI spec (`/v3/api-docs`) and Swagger UI (`/swagger-ui.html`) are served only when the `dev` profile is on. A copy of the spec is committed at [order-service-openapi.json](order-service-openapi.json), and a test fails if it drifts from the code.

## 2. Data (Postgres)

| Table | Key fields |
|---|---|
| `customers` | `id`, `customer_ref` (public ID), `name`, `email` (unique, stored lowercase), `country` (always `IN` for now), `city` |
| `orders` | `id`, `order_number` (unique, e.g. `ORD-100234`), `customer_id`, `status`, `placed_at`, `delivered_at` (empty until delivered), `payment_method`, `currency`, `total_amount`, `source_ref` (the Olist order ID it came from) |
| `order_items` | `id`, `order_id`, `sku`, `product_name`, `category`, `quantity`, `unit_price` |

**Enums** (stored as text columns):

- `status`: `PLACED`, `SHIPPED`, `DELIVERED`, `CANCELLED`
- `payment_method`: `UPI`, `CREDIT_CARD`, `DEBIT_CARD`, `NET_BANKING`, `WALLET`, `CASH_ON_DELIVERY`
- `currency`: `INR` only for now. The column stays so other currencies can be added later without a schema change.

**Decisions:**

- **One `delivered_at` per order.** No per-item delivery dates.
- **One payment method per order.** Split payments aren't modelled.
- **Items store their category and price as they were at purchase,** so later product changes don't alter past orders.
- **Money** uses `numeric(12,2)` in the database and `BigDecimal` in Java. Every amount is stored together with its order's currency.
- **Times** are stored in UTC (`timestamptz`).

## 3. Seed data (from Olist)

Source: the public **Olist Brazilian E-Commerce** dataset on Kaggle, licensed **CC BY-NC-SA 4.0**. We need to credit Olist and share our derived seed data under the same licence. The raw dataset isn't committed.

Olist is **public, real but anonymised** order data. It contains no PII such as names or emails, only hashed IDs, zip prefixes and Brazilian cities. We use it for realistic order patterns and add made-up identity fields ourselves.

| Olist field | Becomes |
|---|---|
| `order_status` | `delivered` becomes `DELIVERED`. `shipped` becomes `SHIPPED`. `canceled` and `unavailable` become `CANCELLED`. Everything else becomes `PLACED`. |
| `order_purchase_timestamp`, `order_delivered_customer_date` | `placed_at` and `delivered_at`, shifted so the dates are recent |
| `product_category_name` (with the English translation file) | `category` |
| `product_id` | `sku` (shortened), plus a generated `product_name` such as "Housewares item 7F3A21" |
| `price` | `unit_price`, converted from BRL to INR at a fixed, made-up rate |
| `payment_type` | Remapped to Indian payment methods (`credit_card` becomes `CREDIT_CARD`, `debit_card` becomes `DEBIT_CARD`, `boleto` becomes `NET_BANKING`, `voucher` becomes `WALLET`), plus a weighted share of `UPI` and `CASH_ON_DELIVERY` |
| `customer_unique_id` | One fake customer each: invented Indian name, `@example.com` email, and an Indian city from our own list |

**Sample size:** about 500 orders, all Indian. The sample is generated by a fixed-seed, repeatable script and committed as CSV under `seed/`. The service loads it only when the `dev` profile is on. Tests use their own small fixtures.

## 4. Testing

- **Unit tests:** request and response mapping, enum mapping and the email check.
- **Integration tests:** run against a real Postgres started by Testcontainers. They cover lookup, a wrong email returning `404`, paging and the page-size limit.
- **Seed check:** the seed loads cleanly, every email ends in `@example.com`, and every order is `INR` with an Indian payment method.

## Known limitations

- **The customer's email is sent in the URL query string** (`?email=`). The service never logs URLs or emails, but proxies, gateways and access logs often record query strings. **To fix in week 6 (security fixes, see [roadmap](roadmap.md)):** move the email to a request header or a POST body, and review what every hop logs.

## Decisions

- **Olist sampling script:** a small Python script in `tools/seed/`. Python is for data tooling, so this follows the rules in CLAUDE.md.
