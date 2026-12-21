package com.loganathan.techstore.notification.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.loganathan.techstore.notification.events.OrderEvent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {
    @Test
    void keepsNewestFirstAndCapsAtFifty() {
        NotificationService service = new NotificationService();
        for (int i = 0; i < 55; i++) {
            service.handle(new OrderEvent(UUID.randomUUID(), "OrderConfirmed", Instant.now(),
                    UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100"), "INR", "UPI_TEST", false,
                    List.of(), null));
        }
        assertThat(service.recent()).hasSize(50);
        assertThat(service.recent().get(0).message()).contains("Order confirmed");
    }
}
