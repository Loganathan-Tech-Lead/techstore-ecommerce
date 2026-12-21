# ADR 0003: Choreography saga with transactional outbox

Date: 2026-12-19
Status: Accepted

## Context

Phase 2 adds checkout across order, inventory and payment services, each
with its own database. A single distributed transaction (XA/2PC) across
PostgreSQL databases and Kafka is not practical, and a synchronous REST
chain (order calls inventory calls payment) would couple availability and
make partial failures hard to compensate.

## Decision

Use a **choreography-based saga** over Kafka:

- Order publishes `OrderCreated`; inventory reserves stock or rejects;
  payment charges (test mode) only after reservation; order confirms or
  cancels; cancellation/failure events trigger inventory compensation
  (release reservation).
- Every producer writes events to a **transactional outbox** table in the
  same local transaction as the business change; a scheduled relay
  publishes to Kafka (at-least-once delivery).
- Every consumer is **idempotent** via a `processed_events` table keyed by
  `eventId`, plus business guards (existing reservation/payment, status
  transitions only from `PENDING`).
- Listener failures retry twice, then go to `<topic>.DLT`.

## Alternatives considered

- **Orchestration saga** (central coordinator service): clearer flow, but
  one more service to run on a 3.5 GiB laptop and a single point of
  coupling. Choreography keeps services independent and demonstrates
  event-driven design, which is a portfolio goal.
- **Synchronous REST with compensating calls**: simpler to trace, but a
  timeout leaves the caller unsure whether the charge happened; events +
  idempotency handle this more honestly.
- **Kafka transactions / exactly-once**: powerful, but the database write
  is outside Kafka, so outbox + idempotent consumers are still required.

## Consequences

- Order confirmation is eventually consistent: the UI polls order status
  (`PENDING -> CONFIRMED/CANCELLED`) instead of assuming instant success.
- Duplicate events are expected and harmless.
- Debugging follows the event chain in service logs / DLT topics; the
  envelope carries `orderId` as the Kafka key for correlation.
- The same event contract can front a real payment provider in Phase 3
  without changing order or inventory services.
