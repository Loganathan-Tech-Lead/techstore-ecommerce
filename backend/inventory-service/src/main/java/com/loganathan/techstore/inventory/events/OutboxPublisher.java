package com.loganathan.techstore.inventory.events;

import com.loganathan.techstore.inventory.domain.OutboxEvent;
import com.loganathan.techstore.inventory.repository.OutboxEventRepository;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Transactional outbox relay: events are written to outbox_events in the same
 * database transaction as the business change, then published here. A crash
 * between commit and publish therefore cannot lose an event; consumers are
 * idempotent because delivery is at-least-once.
 */
@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxEventRepository outbox;
    private final KafkaTemplate<String, String> kafka;

    public OutboxPublisher(OutboxEventRepository outbox, KafkaTemplate<String, String> kafka) {
        this.outbox = outbox;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishPending() {
        for (OutboxEvent event : outbox.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            try {
                kafka.send(event.getTopic(), event.getAggregateId().toString(), event.getPayload())
                        .get(5, TimeUnit.SECONDS);
                event.markPublished();
            } catch (Exception ex) {
                log.warn("Outbox publish failed for {} ({}), will retry: {}",
                        event.getEventType(), event.getId(), ex.getMessage());
                return;
            }
        }
    }
}
