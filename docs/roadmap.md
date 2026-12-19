# TechStore Roadmap

## Phase 1 — Foundation
- [x] Monorepo
- [x] Next.js storefront with search, category filter, product page and cart preview
- [x] Spring Cloud Gateway with routing, CORS and correlation IDs
- [x] Catalog Service with PostgreSQL, Flyway, seed data, search and pagination
- [x] Customer Service with profile and address APIs
- [x] Docker Compose profiles and Dockerfiles
- [x] GitHub Actions CI and Azure Pipelines skeleton
- [ ] Push to GitHub and verify CI
- [ ] Deploy frontend preview to Netlify

## Phase 2 — Commerce flow
- [ ] Cart Service with Redis
- [ ] Order Service with order state machine
- [ ] Inventory Service with stock reservation
- [ ] Payment Service with Stripe test mode and webhook idempotency
- [ ] Kafka events with transactional outbox
- [ ] Saga/compensation for payment and inventory failures
- [ ] Checkout UI and order confirmation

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
