package com.loganathan.techstore.notification.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Shared Phase 2 saga event envelope (JSON on Kafka, key = orderId).
 * Every service keeps its own copy of this record so services stay
 * independently deployable; the wire format is documented in
 * docs/phase2-saga.md and must change compatibly.
 */
public record OrderEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID orderId,
        UUID customerId,
        BigDecimal totalAmount,
        String currency,
        String paymentMethod,
        boolean simulatePaymentFailure,
        List<Item> items,
        String reason) {

    public record Item(String sku, String name, BigDecimal unitPrice, int quantity) { }

    public OrderEvent withType(String newType, String newReason) {
        return new OrderEvent(UUID.randomUUID(), newType, Instant.now(), orderId, customerId,
                totalAmount, currency, paymentMethod, simulatePaymentFailure, items, newReason);
    }
}
