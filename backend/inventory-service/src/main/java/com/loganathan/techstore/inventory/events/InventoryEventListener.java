package com.loganathan.techstore.inventory.events;

import com.loganathan.techstore.inventory.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventListener {
    private final InventoryService service;
    private final EventCodec codec;

    public InventoryEventListener(InventoryService service, EventCodec codec) {
        this.service = service;
        this.codec = codec;
    }

    @KafkaListener(topics = "techstore.order.created", groupId = "inventory-service")
    void onOrderCreated(String payload) {
        service.handleOrderCreated(codec.read(payload));
    }

    @KafkaListener(topics = {"techstore.payment.failed", "techstore.order.cancelled"}, groupId = "inventory-service")
    void onRelease(String payload) {
        service.handleRelease(codec.read(payload));
    }
}
