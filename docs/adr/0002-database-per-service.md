# ADR 0002: Database per service

## Status
Accepted

## Context
Catalog and customer data have different ownership, scaling and security needs. A shared database would make the portfolio look like a distributed monolith.

## Decision
Each microservice owns its database/schema and Flyway migrations. Other services access data through APIs or events, never direct table reads.

## Consequences
- Local Docker uses one PostgreSQL container with separate databases to save RAM.
- Azure can use separate databases on one Flexible Server initially, then split servers if scale or isolation requires it.
- Cross-service consistency is handled with APIs, Kafka events, outbox and saga patterns in Phase 2.
