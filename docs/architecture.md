# TechStore Architecture

## Purpose

TechStore is a learning and portfolio ecommerce platform. It demonstrates production-style architecture without using real customer, payment or business data.

## Phase 2 system

```text
Browser (Next.js storefront, checkout, orders)
  |
  v
Spring Cloud Gateway :8080
  |----------|----------|----------|----------|----------|----------|
  v          v          v          v          v          v          v
Catalog    Customer   Cart      Inventory   Order     Payment   Notification
 :8081      :8082     :8083      :8084      :8085      :8086      :8087
  |          |          |          |          |          |       (in-memory)
catalog_db customer_db cart_db inventory_db order_db payment_db
        PostgreSQL container / Azure Database for PostgreSQL

Kafka (order saga events, transactional outbox, idempotent consumers):
  order.created -> inventory.reserved/rejected -> payment.succeeded/failed
                -> order.confirmed/cancelled -> notification / stock release
```

See [phase2-saga.md](phase2-saga.md) for the sequence, topics and event
envelope, and [ADR 0003](adr/0003-choreography-saga-outbox.md) for the
decision record.

## Service boundaries

| Service | Responsibility | Data owned |
|---|---|---|
| API Gateway | Routing, CORS, correlation IDs; authentication and rate limiting later | None |
| Catalog Service | Categories, products, search, pricing display, demo stock | `catalog_db` |
| Customer Service | Customer profile and addresses; Supabase Auth identity link later | `customer_db` |
| Cart Service | Cart per customer/guest, price snapshots, totals | `cart_db` |
| Order Service | Order lifecycle (`PENDING/CONFIRMED/CANCELLED`), saga events | `order_db` |
| Inventory Service | Stock levels, all-or-nothing reservation, release compensation | `inventory_db` |
| Payment Service | TEST-mode charge stub; provider adapter + webhooks in Phase 3 | `payment_db` |
| Notification Service | Demo notifications (log + recent list); Resend email in Phase 3 | In-memory ring buffer |

## Key decisions

- Next.js is used for the public storefront because product pages need SEO, fast first paint and CDN caching.
- Spring Boot services expose versioned REST APIs and OpenAPI documentation.
- Each service owns its database. Services do not read another service's tables.
- Flyway owns schema changes and demo seed data.
- Kafka carries the Phase 2 order saga (choreography) with the transactional outbox pattern and idempotent consumers; see ADR 0003.
- Supabase is introduced in Phase 3 for authentication; the customer service stores the external auth ID and profile.
- AKS and Helm are introduced in Phase 4. Azure resources should be scaled down or deleted after portfolio demos to control cost.

## Local memory strategy

The Aspire development laptop has limited RAM. Docker Compose profiles allow running only the required parts:

- `infra`: PostgreSQL only
- `backend`: Phase 1 — PostgreSQL + gateway + catalog + customer
- `phase2`: Phase 1 + Kafka + cart/inventory/order/payment/notification (no Redis)
- `cache`: Redis only (optional; Phase 2 does not need it)
- `full`: phase2 + frontend container

Memory limits: Kafka 640m, each new service 320m (notification 256m),
JVM `MaxRAMPercentage=70`. On the 3.5 GiB Aspire, stop other heavy apps
while the full Phase 2 stack runs.

For normal development, run the backend profile in Docker and the frontend with `npm run dev`, or run only one backend service from the IDE while PostgreSQL runs in Docker.
