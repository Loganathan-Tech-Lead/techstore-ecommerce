# Phase 2 Order Saga

TechStore Phase 2 is a **choreography saga**: there is no central orchestrator.
Each service reacts to Kafka events, updates its own database, and publishes
the next event through its **transactional outbox**. Demo data and test
payments only — no real money ever moves.

## Sequence

```text
Browser checkout
  |  POST /api/v1/orders  (gateway :8080)
  v
Order Service :8085        saves order PENDING + outbox row (one transaction)
  |  techstore.order.created          (OrderCreated)
  v
Inventory Service :8084    all-or-nothing stock reservation
  |-- techstore.inventory.reserved   (InventoryReserved) --> Payment Service :8086
  |                                                              test charge
  |                                      |-- techstore.payment.succeeded --> Order: CONFIRMED
  |                                      |                                   + techstore.order.confirmed
  |                                      |                                   --> Notification :8087
  |                                      |-- techstore.payment.failed -----> Order: CANCELLED
  |                                                                          + techstore.order.cancelled
  |                                                                          --> Inventory: release stock
  |                                                                          --> Notification :8087
  |-- techstore.inventory.rejected   (InventoryRejected) --> Order: CANCELLED with reason
```

Order status lifecycle: `PENDING -> CONFIRMED` or `PENDING -> CANCELLED`
(with `failureReason`). Terminal states never change again.

## Topics

| Topic | Producer | Consumers | Meaning |
|---|---|---|---|
| `techstore.order.created` | order-service | inventory-service | New PENDING order needs stock |
| `techstore.inventory.reserved` | inventory-service | payment-service | Stock held; take test payment |
| `techstore.inventory.rejected` | inventory-service | order-service | Unknown SKU or insufficient stock |
| `techstore.payment.succeeded` | payment-service | order-service | Test charge OK |
| `techstore.payment.failed` | payment-service | order-service, inventory-service, notification-service | Test charge failed; cancel + release |
| `techstore.order.confirmed` | order-service | notification-service | Saga completed |
| `techstore.order.cancelled` | order-service | inventory-service | Compensation: release reservation |
| `<topic>.DLT` | any consumer | (manual inspection) | Poison records after retries |

Kafka key is always the `orderId`, so events for one order stay ordered
within a partition.

## Event envelope (JSON)

Every topic carries the same envelope shape; each service keeps its own copy
of the record class so services remain independently deployable. Changes
must be backward compatible (add fields, never rename/remove).

```json
{
  "eventId": "uuid-unique-per-event",
  "eventType": "OrderCreated",
  "occurredAt": "2026-12-19T08:00:00Z",
  "orderId": "uuid",
  "customerId": "30000000-0000-4000-8000-000000000001",
  "totalAmount": 3999.00,
  "currency": "INR",
  "paymentMethod": "UPI_TEST",
  "simulatePaymentFailure": false,
  "items": [
    {"sku": "ACC-MOUSE-PRO", "name": "Precision Pro Wireless Mouse", "unitPrice": 3999.00, "quantity": 1}
  ],
  "reason": null
}
```

`paymentMethod` is one of `UPI_TEST`, `CARD_TEST`, `COD`.
`simulatePaymentFailure` is a demo switch from checkout: when true (and the
method is not COD) the test payment fails so the compensation path can be
demonstrated. `reason` is set on rejection/failure/cancellation events.

## Transactional outbox

Publishing to Kafka inside a database transaction is unsafe (the commit can
fail after the send, or the send can fail after the commit). Instead:

1. The service writes the business change **and** an `outbox_events` row in
   the same local transaction.
2. A scheduled relay (`OutboxPublisher`, every 1s) sends unpublished rows to
   Kafka and stamps `published_at`.
3. A crash between commit and publish loses nothing; the relay retries.

Delivery is therefore **at-least-once**: a crash after send but before
stamping `published_at` re-sends the event.

## Idempotent consumers

Because delivery is at-least-once, every consumer records `eventId` in its
`processed_events` table inside the same transaction as its business change.
A redelivered event is detected and ignored. Business guards add a second
layer: inventory checks for an existing reservation, payment checks for an
existing payment per order, and order status transitions only fire from
`PENDING`.

## Retries and dead letters

Listener errors retry twice with a 1-second back-off
(`DefaultErrorHandler` + `FixedBackOff`). A record that still fails is
published to `<topic>.DLT` by `DeadLetterPublishingRecoverer`, so one poison
message cannot block the saga. Inspect a DLT with:

```bash
docker compose --profile phase2 exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 --topic techstore.order.created.DLT --from-beginning
```

## Known Phase 2 simplifications (Phase 3 hardening)

- Item prices are client snapshots validated `> 0`. Phase 3 re-verifies
  prices against Catalog Service before accepting an order.
- No authentication yet; checkout uses the seeded demo customer.
- Payment is a local TEST stub behind the same event contract a real
  provider adapter (Razorpay/Stripe test mode) will use.
- Notifications are logged + kept in an in-memory ring buffer
  (`GET /api/v1/notifications/recent`); Phase 3 sends real email via Resend.
