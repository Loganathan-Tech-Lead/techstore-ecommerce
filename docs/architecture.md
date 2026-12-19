# TechStore Architecture

## Purpose

TechStore is a learning and portfolio ecommerce platform. It demonstrates production-style architecture without using real customer, payment or business data.

## Phase 1 system

```text
Browser
  |
  v
Next.js storefront (Netlify or Docker)
  |
  v
Spring Cloud Gateway :8080
  |-----------------------------|
  v                             v
Catalog Service :8081     Customer Service :8082
  |                             |
  v                             v
catalog_db                  customer_db
        PostgreSQL container / Azure Database for PostgreSQL
```

## Service boundaries

| Service | Responsibility | Data owned |
|---|---|---|
| API Gateway | Routing, CORS, correlation IDs; authentication and rate limiting later | None |
| Catalog Service | Categories, products, search, pricing display, demo stock | `catalog_db` |
| Customer Service | Customer profile and addresses; Supabase Auth identity link later | `customer_db` |
| Cart Service | Phase 2 cart and checkout preparation | Redis/PostgreSQL |
| Order Service | Phase 2 order lifecycle and saga state | `order_db` |
| Inventory Service | Phase 2 stock reservation | `inventory_db` |
| Payment Service | Phase 2 test payment, webhooks, refunds | `payment_db` |
| Notification Service | Phase 3 email and recap jobs | Notification log |

## Key decisions

- Next.js is used for the public storefront because product pages need SEO, fast first paint and CDN caching.
- Spring Boot services expose versioned REST APIs and OpenAPI documentation.
- Each service owns its database. Services do not read another service's tables.
- Flyway owns schema changes and demo seed data.
- Kafka is introduced in Phase 2 with the transactional outbox pattern for order/payment/inventory events.
- Supabase is introduced in Phase 3 for authentication; the customer service stores the external auth ID and profile.
- AKS and Helm are introduced in Phase 4. Azure resources should be scaled down or deleted after portfolio demos to control cost.

## Local memory strategy

The Aspire development laptop has limited RAM. Docker Compose profiles allow running only the required parts:

- `infra`: PostgreSQL only
- `backend`: PostgreSQL + gateway + catalog + customer
- `full`: backend + frontend container
- `phase2`: Redis + Kafka for later commerce flow

For normal development, run the backend profile in Docker and the frontend with `npm run dev`, or run only one backend service from the IDE while PostgreSQL runs in Docker.
