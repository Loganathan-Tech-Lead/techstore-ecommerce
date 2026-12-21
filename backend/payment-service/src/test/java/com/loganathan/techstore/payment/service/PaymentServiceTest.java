package com.loganathan.techstore.payment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.loganathan.techstore.payment.domain.OutboxEvent;
import com.loganathan.techstore.payment.domain.Payment;
import com.loganathan.techstore.payment.events.EventCodec;
import com.loganathan.techstore.payment.events.OrderEvent;
import com.loganathan.techstore.payment.repository.OutboxEventRepository;
import com.loganathan.techstore.payment.repository.PaymentRepository;
import com.loganathan.techstore.payment.repository.ProcessedEventRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class PaymentServiceTest {
    private final PaymentRepository payments = mock(PaymentRepository.class);
    private final ProcessedEventRepository processed = mock(ProcessedEventRepository.class);
    private final OutboxEventRepository outbox = mock(OutboxEventRepository.class);
    private final PaymentService service = new PaymentService(payments, processed, outbox, new EventCodec());

    private OrderEvent event(boolean simulateFailure, String method) {
        return new OrderEvent(UUID.randomUUID(), "InventoryReserved", Instant.now(), UUID.randomUUID(),
                UUID.randomUUID(), new BigDecimal("3999"), "INR", method, simulateFailure,
                List.of(new OrderEvent.Item("ACC-MOUSE-PRO", "Mouse", new BigDecimal("3999"), 1)), null);
    }

    @Test
    void simulatedFailureWritesFailedPaymentAndEvent() {
        service.handleInventoryReserved(event(true, "UPI_TEST"));

        ArgumentCaptor<Payment> payment = ArgumentCaptor.forClass(Payment.class);
        verify(payments).save(payment.capture());
        assertThat(payment.getValue().getStatus()).isEqualTo(Payment.Status.FAILED);
        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outbox).save(captor.capture());
        assertThat(captor.getValue().getTopic()).isEqualTo("techstore.payment.failed");
    }

    @Test
    void normalTestPaymentSucceeds() {
        service.handleInventoryReserved(event(false, "CARD_TEST"));

        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outbox).save(captor.capture());
        assertThat(captor.getValue().getTopic()).isEqualTo("techstore.payment.succeeded");
    }

    @Test
    void codIgnoresSimulatedFailure() {
        service.handleInventoryReserved(event(true, "COD"));

        ArgumentCaptor<Payment> payment = ArgumentCaptor.forClass(Payment.class);
        verify(payments).save(payment.capture());
        assertThat(payment.getValue().getStatus()).isEqualTo(Payment.Status.SUCCEEDED);
    }
}
