package com.loganathan.techstore.payment.service;

import com.loganathan.techstore.payment.api.dto.PaymentDtos.PaymentResponse;
import com.loganathan.techstore.payment.domain.OutboxEvent;
import com.loganathan.techstore.payment.domain.Payment;
import com.loganathan.techstore.payment.domain.ProcessedEvent;
import com.loganathan.techstore.payment.events.EventCodec;
import com.loganathan.techstore.payment.events.OrderEvent;
import com.loganathan.techstore.payment.repository.OutboxEventRepository;
import com.loganathan.techstore.payment.repository.PaymentRepository;
import com.loganathan.techstore.payment.repository.ProcessedEventRepository;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * TEST payments only: no provider, no card data, no money moves.
 * A charge fails only when the demo simulatePaymentFailure flag is set;
 * COD always "succeeds" (pay on delivery). Phase 3 swaps this class for a
 * provider adapter (Razorpay/Stripe test mode) behind the same events.
 */
@Service
public class PaymentService {
    public static final String TOPIC_SUCCEEDED = "techstore.payment.succeeded";
    public static final String TOPIC_FAILED = "techstore.payment.failed";

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository payments;
    private final ProcessedEventRepository processed;
    private final OutboxEventRepository outbox;
    private final EventCodec codec;

    public PaymentService(PaymentRepository payments, ProcessedEventRepository processed,
                          OutboxEventRepository outbox, EventCodec codec) {
        this.payments = payments;
        this.processed = processed;
        this.outbox = outbox;
        this.codec = codec;
    }

    @Transactional
    public void handleInventoryReserved(OrderEvent event) {
        if (processed.existsById(event.eventId())) {
            log.info("Duplicate InventoryReserved {} ignored", event.eventId());
            return;
        }
        processed.save(new ProcessedEvent(event.eventId(), event.eventType()));
        if (payments.existsByOrderId(event.orderId())) {
            return;
        }
        boolean fail = event.simulatePaymentFailure() && !"COD".equals(event.paymentMethod());
        Payment payment = new Payment(event.orderId(), event.customerId(), event.totalAmount(), event.currency(),
                event.paymentMethod(),
                fail ? Payment.Status.FAILED : Payment.Status.SUCCEEDED,
                fail ? "Simulated test payment failure (demo switch)" : null);
        payments.save(payment);
        OrderEvent result = fail
                ? event.withType("PaymentFailed", payment.getFailureReason())
                : event.withType("PaymentSucceeded", null);
        outbox.save(new OutboxEvent(event.orderId(), result.eventType(),
                fail ? TOPIC_FAILED : TOPIC_SUCCEEDED, codec.write(result)));
        log.info("TEST payment for order {} -> {}", event.orderId(), payment.getStatus());
    }

    @Transactional(readOnly = true)
    public PaymentResponse byOrder(UUID orderId) {
        return payments.findByOrderId(orderId).map(PaymentResponse::from)
                .orElseThrow(() -> new PaymentExceptions.NotFoundException("No payment for order: " + orderId));
    }
}
