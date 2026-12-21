package com.loganathan.techstore.payment.events;

import com.loganathan.techstore.payment.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventListener {
    private final PaymentService service;
    private final EventCodec codec;

    public PaymentEventListener(PaymentService service, EventCodec codec) {
        this.service = service;
        this.codec = codec;
    }

    @KafkaListener(topics = "techstore.inventory.reserved", groupId = "payment-service")
    void onInventoryReserved(String payload) { service.handleInventoryReserved(codec.read(payload)); }
}
