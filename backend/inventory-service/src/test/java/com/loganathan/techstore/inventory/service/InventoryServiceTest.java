package com.loganathan.techstore.inventory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.loganathan.techstore.inventory.domain.InventoryItem;
import com.loganathan.techstore.inventory.domain.OutboxEvent;
import com.loganathan.techstore.inventory.events.EventCodec;
import com.loganathan.techstore.inventory.events.OrderEvent;
import com.loganathan.techstore.inventory.repository.InventoryItemRepository;
import com.loganathan.techstore.inventory.repository.OutboxEventRepository;
import com.loganathan.techstore.inventory.repository.ProcessedEventRepository;
import com.loganathan.techstore.inventory.repository.ReservationRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class InventoryServiceTest {
    private final InventoryItemRepository inventory = mock(InventoryItemRepository.class);
    private final ReservationRepository reservations = mock(ReservationRepository.class);
    private final ProcessedEventRepository processed = mock(ProcessedEventRepository.class);
    private final OutboxEventRepository outbox = mock(OutboxEventRepository.class);
    private final InventoryService service =
            new InventoryService(inventory, reservations, processed, outbox, new EventCodec());

    private OrderEvent event(int quantity) {
        return new OrderEvent(UUID.randomUUID(), "OrderCreated", Instant.now(), UUID.randomUUID(),
                UUID.randomUUID(), new BigDecimal("3999"), "INR", "UPI_TEST", false,
                List.of(new OrderEvent.Item("ACC-MOUSE-PRO", "Mouse", new BigDecimal("3999"), quantity)), null);
    }

    @Test
    void reservesStockAndWritesReservedOutbox() {
        InventoryItem stock = new InventoryItem("ACC-MOUSE-PRO", "Mouse", 10);
        when(inventory.findById("ACC-MOUSE-PRO")).thenReturn(Optional.of(stock));

        service.handleOrderCreated(event(2));

        assertThat(stock.getAvailableQuantity()).isEqualTo(8);
        assertThat(stock.getReservedQuantity()).isEqualTo(2);
        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outbox).save(captor.capture());
        assertThat(captor.getValue().getTopic()).isEqualTo("techstore.inventory.reserved");
    }

    @Test
    void rejectsWhenStockInsufficient() {
        InventoryItem stock = new InventoryItem("ACC-MOUSE-PRO", "Mouse", 1);
        when(inventory.findById("ACC-MOUSE-PRO")).thenReturn(Optional.of(stock));

        service.handleOrderCreated(event(5));

        assertThat(stock.getAvailableQuantity()).isEqualTo(1);
        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outbox).save(captor.capture());
        assertThat(captor.getValue().getTopic()).isEqualTo("techstore.inventory.rejected");
        verify(reservations, never()).save(any());
    }

    @Test
    void duplicateEventIsIgnored() {
        OrderEvent event = event(1);
        when(processed.existsById(event.eventId())).thenReturn(true);

        service.handleOrderCreated(event);

        verify(outbox, never()).save(any());
        verify(inventory, never()).save(any());
    }
}
