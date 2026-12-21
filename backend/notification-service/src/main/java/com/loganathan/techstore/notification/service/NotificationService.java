package com.loganathan.techstore.notification.service;

import com.loganathan.techstore.notification.events.OrderEvent;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Demo notification sink: logs a structured message and keeps the last 50 in
 * memory for the UI. Phase 3 replaces the log line with Resend email.
 */
@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    static final int MAX_RECENT = 50;

    public record Notification(UUID orderId, String type, String message, Instant createdAt) { }

    private final ConcurrentLinkedDeque<Notification> recent = new ConcurrentLinkedDeque<>();

    public void handle(OrderEvent event) {
        String message = switch (event.eventType()) {
            case "OrderConfirmed" -> "Order confirmed: " + event.orderId()
                    + " total " + event.currency() + " " + event.totalAmount();
            case "PaymentFailed" -> "Payment failed for order " + event.orderId()
                    + ": " + event.reason();
            default -> event.eventType() + " for order " + event.orderId();
        };
        log.info("NOTIFICATION customer={} type={} message=\"{}\"", event.customerId(), event.eventType(), message);
        recent.addFirst(new Notification(event.orderId(), event.eventType(), message, Instant.now()));
        while (recent.size() > MAX_RECENT) {
            recent.pollLast();
        }
    }

    public List<Notification> recent() {
        return List.copyOf(recent);
    }
}
