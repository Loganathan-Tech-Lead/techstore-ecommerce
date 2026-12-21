package com.loganathan.techstore.inventory.service;

import com.loganathan.techstore.inventory.api.dto.InventoryDtos.StockResponse;
import com.loganathan.techstore.inventory.domain.InventoryItem;
import com.loganathan.techstore.inventory.domain.OutboxEvent;
import com.loganathan.techstore.inventory.domain.ProcessedEvent;
import com.loganathan.techstore.inventory.domain.Reservation;
import com.loganathan.techstore.inventory.events.EventCodec;
import com.loganathan.techstore.inventory.events.OrderEvent;
import com.loganathan.techstore.inventory.repository.InventoryItemRepository;
import com.loganathan.techstore.inventory.repository.OutboxEventRepository;
import com.loganathan.techstore.inventory.repository.ProcessedEventRepository;
import com.loganathan.techstore.inventory.repository.ReservationRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
    public static final String TOPIC_RESERVED = "techstore.inventory.reserved";
    public static final String TOPIC_REJECTED = "techstore.inventory.rejected";

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final InventoryItemRepository inventory;
    private final ReservationRepository reservations;
    private final ProcessedEventRepository processed;
    private final OutboxEventRepository outbox;
    private final EventCodec codec;

    public InventoryService(InventoryItemRepository inventory, ReservationRepository reservations,
                            ProcessedEventRepository processed, OutboxEventRepository outbox, EventCodec codec) {
        this.inventory = inventory;
        this.reservations = reservations;
        this.processed = processed;
        this.outbox = outbox;
        this.codec = codec;
    }

    @Transactional(readOnly = true)
    public StockResponse stock(String sku) {
        return inventory.findById(sku.trim().toUpperCase())
                .map(StockResponse::from)
                .orElseThrow(() -> new InventoryExceptions.NotFoundException("Unknown SKU: " + sku));
    }

    @Transactional(readOnly = true)
    public List<StockResponse> allStock() {
        return inventory.findAll().stream().map(StockResponse::from).toList();
    }

    /** All-or-nothing reservation for an OrderCreated event. Idempotent by eventId. */
    @Transactional
    public void handleOrderCreated(OrderEvent event) {
        if (processed.existsById(event.eventId())) {
            log.info("Duplicate OrderCreated {} ignored", event.eventId());
            return;
        }
        processed.save(new ProcessedEvent(event.eventId(), event.eventType()));

        if (reservations.existsById(event.orderId())) {
            return;
        }
        String problem = null;
        for (OrderEvent.Item item : event.items()) {
            InventoryItem stock = inventory.findById(item.sku()).orElse(null);
            if (stock == null) {
                problem = "Unknown SKU: " + item.sku();
                break;
            }
            if (!stock.canReserve(item.quantity())) {
                problem = "Insufficient stock for " + item.sku()
                        + ": requested " + item.quantity() + ", available " + stock.getAvailableQuantity();
                break;
            }
        }
        if (problem != null) {
            OrderEvent rejected = event.withType("InventoryRejected", problem);
            outbox.save(new OutboxEvent(event.orderId(), rejected.eventType(), TOPIC_REJECTED, codec.write(rejected)));
            log.info("Order {} rejected: {}", event.orderId(), problem);
            return;
        }
        Reservation reservation = new Reservation(event.orderId());
        for (OrderEvent.Item item : event.items()) {
            InventoryItem stock = inventory.findById(item.sku()).orElseThrow();
            stock.reserve(item.quantity());
            inventory.save(stock);
            reservation.addItem(item.sku(), item.quantity());
        }
        reservations.save(reservation);
        OrderEvent reserved = event.withType("InventoryReserved", null);
        outbox.save(new OutboxEvent(event.orderId(), reserved.eventType(), TOPIC_RESERVED, codec.write(reserved)));
        log.info("Order {} stock reserved", event.orderId());
    }

    /** Compensation: release a reservation after payment failure / cancellation. Idempotent. */
    @Transactional
    public void handleRelease(OrderEvent event) {
        if (processed.existsById(event.eventId())) {
            return;
        }
        processed.save(new ProcessedEvent(event.eventId(), event.eventType()));
        reservations.findById(event.orderId()).ifPresent(reservation -> {
            if (reservation.getStatus() != Reservation.Status.RESERVED) {
                return;
            }
            reservation.getItems().forEach(item ->
                    inventory.findById(item.getSku()).ifPresent(stock -> {
                        stock.release(item.getQuantity());
                        inventory.save(stock);
                    }));
            reservation.markReleased();
            reservations.save(reservation);
            log.info("Order {} reservation released ({})", event.orderId(), event.eventType());
        });
    }
}
