# TechStore

TechStore is a learning and portfolio ecommerce platform built to demonstrate modern Java microservices, a high-performance Next.js storefront, event-driven design, Docker, Kubernetes and Azure CI/CD.

> Demo project only: products, customers, prices and payments are sample/test data.

## Phase 1 included

- **Frontend:** Next.js 16, React 19, TypeScript, Tailwind CSS
- **Backend:** Java 21, Spring Boot 4.2, Spring Cloud Gateway
- **Services:** API Gateway, Catalog Service, Customer Service
- **Database:** PostgreSQL with Flyway migrations and seed data
- **API docs:** OpenAPI / Swagger UI for catalog and customer services
- **Local runtime:** Docker Compose profiles designed for a low-RAM laptop
- **CI:** GitHub Actions and Azure Pipelines skeleton

## Architecture

```text
Next.js Storefront
        |
        v
Spring Cloud Gateway :8080
   |                 |
   v                 v
Catalog :8081     Customer :8082
   |                 |
catalog_db        customer_db
```

![TechStore Phase 1 Architecture](docs/architecture.svg)

See [docs/architecture.md](docs/architecture.md) and [docs/roadmap.md](docs/roadmap.md).

## Run Phase 1 locally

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

- Storefront: http://localhost:3000
- Gateway health: http://localhost:8080/actuator/health
- Products API: http://localhost:8080/api/v1/products
- Catalog Swagger: http://localhost:8081/swagger-ui.html
- Customer Swagger: http://localhost:8082/swagger-ui.html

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
- Architecture decision records and a phased roadmap to Kafka, Supabase, Stripe test mode, AKS and Azure Pipelines

## Next phase

Phase 2 adds cart, order, inventory, payment test mode, Kafka events, transactional outbox and checkout.
