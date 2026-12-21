package com.loganathan.techstore.order.events;

import com.loganathan.techstore.order.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {
    private final OrderService service;
    private final EventCodec codec;

    public OrderEventListener(OrderService service, EventCodec codec) {
        this.service = service;
        this.codec = codec;
    }

    @KafkaListener(topics = "techstore.inventory.rejected", groupId = "order-service")
    void onInventoryRejected(String payload) { service.handleInventoryRejected(codec.read(payload)); }

    @KafkaListener(topics = "techstore.payment.succeeded", groupId = "order-service")
    void onPaymentSucceeded(String payload) { service.handlePaymentSucceeded(codec.read(payload)); }

    @KafkaListener(topics = "techstore.payment.failed", groupId = "order-service")
    void onPaymentFailed(String payload) { service.handlePaymentFailed(codec.read(payload)); }
}
