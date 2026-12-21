package com.loganathan.techstore.order.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.loganathan.techstore.order.api.dto.OrderDtos.CreateOrderRequest;
import com.loganathan.techstore.order.api.dto.OrderDtos.OrderItemRequest;
import com.loganathan.techstore.order.api.dto.OrderDtos.OrderResponse;
import com.loganathan.techstore.order.domain.Order;
import com.loganathan.techstore.order.domain.OutboxEvent;
import com.loganathan.techstore.order.events.EventCodec;
import com.loganathan.techstore.order.events.OrderEvent;
import com.loganathan.techstore.order.repository.OrderRepository;
import com.loganathan.techstore.order.repository.OutboxEventRepository;
import com.loganathan.techstore.order.repository.ProcessedEventRepository;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class OrderServiceTest {
    private final OrderRepository orders = mock(OrderRepository.class);
    private final ProcessedEventRepository processed = mock(ProcessedEventRepository.class);
    private final OutboxEventRepository outbox = mock(OutboxEventRepository.class);
    private final OrderService service = new OrderService(orders, processed, outbox, new EventCodec());

    private void setId(Order order, UUID id) throws Exception {
        Field field = Order.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(order, id);
    }

    @Test
    void createSavesPendingOrderAndOutboxEvent() throws Exception {
        UUID orderId = UUID.randomUUID();
        when(orders.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            setId(order, orderId);
            return order;
        });

        OrderResponse response = service.create(new CreateOrderRequest(UUID.randomUUID(),
                List.of(new OrderItemRequest("ACC-MOUSE-PRO", "Mouse", new BigDecimal("3999"), 2)),
                Order.PaymentMethod.UPI_TEST, false, "INR"));

        assertThat(response.status()).isEqualTo("PENDING");
        assertThat(response.totalAmount()).isEqualByComparingTo("7998");
        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outbox).save(captor.capture());
        assertThat(captor.getValue().getTopic()).isEqualTo("techstore.order.created");
        assertThat(captor.getValue().getPayload()).contains("OrderCreated").contains("ACC-MOUSE-PRO");
    }

    @Test
    void paymentFailureCancelsAndWritesCancelledOutbox() throws Exception {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(UUID.randomUUID(), Order.PaymentMethod.CARD_TEST, true, "INR");
        order.addItem("ACC-MOUSE-PRO", "Mouse", new BigDecimal("3999"), 1);
        setId(order, orderId);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        OrderEvent failed = new OrderEvent(UUID.randomUUID(), "PaymentFailed", Instant.now(), orderId,
                order.getCustomerId(), new BigDecimal("3999"), "INR", "CARD_TEST", true,
                List.of(new OrderEvent.Item("ACC-MOUSE-PRO", "Mouse", new BigDecimal("3999"), 1)),
                "Simulated test payment failure");
        service.handlePaymentFailed(failed);

        assertThat(order.getStatus()).isEqualTo(Order.Status.CANCELLED);
        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outbox).save(captor.capture());
        assertThat(captor.getValue().getTopic()).isEqualTo("techstore.order.cancelled");
    }
}
