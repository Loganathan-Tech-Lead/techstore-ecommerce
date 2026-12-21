package com.loganathan.techstore.notification.events;

import com.loganathan.techstore.notification.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {
    private final NotificationService service;
    private final EventCodec codec;

    public NotificationEventListener(NotificationService service, EventCodec codec) {
        this.service = service;
        this.codec = codec;
    }

    @KafkaListener(topics = {"techstore.order.confirmed", "techstore.payment.failed"},
            groupId = "notification-service")
    void onEvent(String payload) { service.handle(codec.read(payload)); }
}
