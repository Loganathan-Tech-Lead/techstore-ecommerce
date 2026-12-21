# TechStore Roadmap

## Phase 1 — Foundation
- [x] Monorepo
- [x] Next.js storefront with search, category filter, product page and cart preview
- [x] Spring Cloud Gateway with routing, CORS and correlation IDs
- [x] Catalog Service with PostgreSQL, Flyway, seed data, search and pagination
- [x] Customer Service with profile and address APIs
- [x] Docker Compose profiles and Dockerfiles
- [x] GitHub Actions CI and Azure Pipelines skeleton
- [x] Push to GitHub and verify CI (Loganathan-Tech-Lead/techstore-ecommerce, CI green 2026-12-19)
- [ ] Deploy frontend preview to Netlify

## Phase 2 — Commerce flow
- [x] Cart Service (PostgreSQL cart per customer/guest; Redis optional via `cache` profile)
- [x] Order Service with order state machine (`PENDING/CONFIRMED/CANCELLED`)
- [x] Inventory Service with all-or-nothing stock reservation and release
- [x] Payment Service TEST stub (provider test mode + webhook idempotency in Phase 3)
- [x] Kafka events with transactional outbox and idempotent consumers
- [x] Choreography saga/compensation for payment and inventory failures
- [x] Checkout UI, orders list/detail with live status polling
- [x] Notification Service demo sink (log + recent list)
- [ ] Run Phase 2 on Aspire, smoke test, commit and push (CI green)

## Phase 3 — Integrations
- [ ] Supabase Auth and JWT validation
- [ ] Resend welcome/order/recap emails
- [ ] Cloudflare Turnstile on sign-in and checkout forms
- [ ] PostHog product analytics with privacy rules
- [ ] Cloudflare R2 product images and encrypted backups
- [ ] Smallest.ai voice form filling with user confirmation
- [ ] Admin product/customer/order screens

## Phase 4 — Azure and portfolio finish
- [ ] Azure Container Registry
- [ ] AKS with Helm charts, ingress, TLS, probes, HPA and resource limits
- [ ] Azure Pipelines deployment with approval
- [ ] OpenTelemetry, Prometheus/Grafana and log aggregation
- [ ] Load test and security checklist
- [ ] Architecture screenshots, demo video and portfolio README polish
- [ ] Scale down/delete demo Azure resources after recording
