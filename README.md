# TechStore

TechStore is a learning and portfolio ecommerce platform built to demonstrate modern Java microservices, a high-performance Next.js storefront, event-driven design, Docker, Kubernetes and Azure CI/CD.

> Demo project only: products, customers, prices and payments are sample/test data.

## Included so far

- **Frontend:** Next.js 16, React 19, TypeScript, Tailwind CSS — catalog,
  cart, checkout, orders with live status
- **Backend:** Java 21, Spring Boot 4.2, Spring Cloud Gateway, Spring Kafka
- **Services:** API Gateway, Catalog, Customer, Cart, Inventory, Order,
  Payment (TEST stub), Notification (demo sink)
- **Database:** PostgreSQL, database-per-service, Flyway migrations + seed data
- **Events:** Kafka choreography saga with transactional outbox and
  idempotent consumers ([docs/phase2-saga.md](docs/phase2-saga.md))
- **API docs:** OpenAPI / Swagger UI per service
- **Local runtime:** Docker Compose profiles designed for a low-RAM laptop
- **CI:** GitHub Actions (backend verify + frontend lint/typecheck/build)
  and Azure Pipelines skeleton

## Architecture

```text
Next.js Storefront (catalog, cart, checkout, orders)
        |
        v
Spring Cloud Gateway :8080
   |--------|--------|--------|--------|--------|--------|
   v        v        v        v        v        v        v
Catalog  Customer   Cart   Inventory  Order   Payment  Notification
 :8081    :8082    :8083     :8084    :8085    :8086      :8087
   |        |        |         |        |        |
catalog_db customer_db cart_db inventory_db order_db payment_db

Kafka saga: order.created -> inventory.reserved/rejected
          -> payment.succeeded/failed -> order.confirmed/cancelled
```

![TechStore Phase 1 Architecture](docs/architecture.svg)

See [docs/architecture.md](docs/architecture.md) and [docs/roadmap.md](docs/roadmap.md).

## Run Phase 2 locally (current)

Prerequisites: Docker with Compose, Node.js 22+ for the frontend dev server.

First time only, on an existing Phase 1 PostgreSQL volume, create the new
databases (idempotent; fresh volumes get them from the init script):

```bash
./scripts/init-phase2-dbs.sh
```

Start PostgreSQL + Kafka + all backend services:

```bash
./scripts/run-phase2.sh
```

In another terminal, start the frontend:

```bash
cd frontend
npm install
cp .env.example .env.local
npm run dev
```

Open the storefront (port 3001 if 3000 is busy), add a product, check out
with a test payment, and watch the order move Processing -> Confirmed.
Tick **"Demo: simulate payment failure"** at checkout to see the saga
cancel the order and release stock instead.

Saga smoke test (success + failure + stock checks, through the gateway):

```bash
./scripts/smoke-phase2.sh
```

RAM note: Phase 2 runs 8 backend containers + Kafka + PostgreSQL. On a
3.5 GiB laptop, stop Phase 1 containers first (`./scripts/stop-local.sh`),
close heavy browser tabs, and do not run a local LLM at the same time.

## Run Phase 2 split-host (Aspire + Sony)

If one laptop cannot handle all 10 Phase 2 containers, split them:
Sony runs PostgreSQL, Kafka, inventory, payment and notification;
Aspire runs gateway, catalog, customer, cart, order and the frontend.
Full step-by-step guide: [docs/split-host-aspire-sony.md](docs/split-host-aspire-sony.md).

```bash
# Sony terminal (first)
./scripts/run-sony-infra.sh
# Aspire terminal (after Sony healthy)
./scripts/run-aspire-phase2.sh
./scripts/smoke-phase2.sh
```

## Run Phase 1 only

Phase 1 subset (catalog + customer + gateway, no Kafka):

Prerequisites: Docker with Compose, Java 21, Maven or the included Maven wrapper, Node.js 22+.

Start PostgreSQL and backend services:

```bash
cp .env.example .env
./scripts/run-phase1.sh
```

In another terminal, start the frontend:

```bash
cd frontend
npm install
cp .env.example .env.local
npm run dev
```

Open:

- Storefront: http://localhost:3000 (or 3001 when 3000 is in use)
- Gateway health: http://localhost:8080/actuator/health
- Products API: http://localhost:8080/api/v1/products
- Orders API: http://localhost:8080/api/v1/orders?customerId=30000000-0000-4000-8000-000000000001
- Inventory API: http://localhost:8080/api/v1/inventory/ACC-MOUSE-PRO
- Swagger UI: catalog :8081, customer :8082, cart :8083, inventory :8084,
  order :8085, payment :8086, notification :8087 (path `/swagger-ui.html`)

Run the complete container stack instead:

```bash
./scripts/run-full-local.sh
```

Stop local containers:

```bash
./scripts/stop-local.sh
```

Smoke test:

```bash
./scripts/smoke-test.sh
```

## Tests and checks

Backend:

```bash
./mvnw -B verify
```

Frontend:

```bash
cd frontend
npm ci
npm run lint
npm run typecheck
npm run build
```

## Repository layout

```text
backend/
  api-gateway/
  catalog-service/
  customer-service/
  cart-service/
  inventory-service/
  order-service/
  payment-service/
  notification-service/
frontend/
  src/app/
  src/components/
  src/lib/
infra/
  postgres/
docs/
  adr/
scripts/
docker-compose.yml
azure-pipelines.yml
```

## Portfolio highlights

- Database-per-service boundaries from the first phase
- Versioned REST APIs with validation and RFC-style problem responses
- Correlation IDs at the gateway
- Flyway-managed schema and repeatable demo seed data
- Server-rendered catalog with demo fallback for Netlify preview
- Docker resource limits and Compose profiles for low-RAM development
- Choreography saga over Kafka with transactional outbox, idempotent consumers, compensation and dead-letter topics
- Architecture decision records and a phased roadmap to Supabase, payment provider test mode, AKS and Azure Pipelines

## Next phase

Phase 3 adds Supabase Auth, Resend email, Cloudflare Turnstile/R2, PostHog,
Smallest.ai voice form filling, admin screens, server-side price
verification, and a real payment provider in test mode.

## Phase 4 — Azure (AKS)

See `docs/azure-deployment.md`. Region: `indiasouthcentral` (verified
2026-12-20: policy-allowed, Standard_B2ms unrestricted; AKS 1.34). Run
Azure steps in Portal Cloud Shell (post2logn), not Aspire local `az`.
First step creates nothing:

```bash
./infra/azure/00-check-subscription.sh
```
