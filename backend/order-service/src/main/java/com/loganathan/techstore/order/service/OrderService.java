package com.loganathan.techstore.order.service;

import com.loganathan.techstore.order.api.dto.OrderDtos.CreateOrderRequest;
import com.loganathan.techstore.order.api.dto.OrderDtos.OrderResponse;
import com.loganathan.techstore.order.domain.Order;
import com.loganathan.techstore.order.domain.OutboxEvent;
import com.loganathan.techstore.order.domain.ProcessedEvent;
import com.loganathan.techstore.order.events.EventCodec;
import com.loganathan.techstore.order.events.OrderEvent;
import com.loganathan.techstore.order.repository.OrderRepository;
import com.loganathan.techstore.order.repository.OutboxEventRepository;
import com.loganathan.techstore.order.repository.ProcessedEventRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    public static final String TOPIC_CREATED = "techstore.order.created";
    public static final String TOPIC_CONFIRMED = "techstore.order.confirmed";
    public static final String TOPIC_CANCELLED = "techstore.order.cancelled";

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orders;
    private final ProcessedEventRepository processed;
    private final OutboxEventRepository outbox;
    private final EventCodec codec;

    public OrderService(OrderRepository orders, ProcessedEventRepository processed,
                        OutboxEventRepository outbox, EventCodec codec) {
        this.orders = orders;
        this.processed = processed;
        this.outbox = outbox;
        this.codec = codec;
    }

    /** Saves the PENDING order and its OrderCreated outbox row in one transaction. */
    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        Order order = new Order(request.customerId(), request.paymentMethod(),
                request.simulatePaymentFailure(), request.currency());
        request.items().forEach(item ->
                order.addItem(item.sku().trim(), item.name().trim(), item.unitPrice(), item.quantity()));
        Order saved = orders.save(order);
        OrderEvent event = toEvent(saved, "OrderCreated", null);
        outbox.save(new OutboxEvent(saved.getId(), event.eventType(), TOPIC_CREATED, codec.write(event)));
        log.info("Order {} created PENDING total {}", saved.getId(), saved.getTotalAmount());
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse get(UUID id) {
        return orders.findById(id).map(OrderResponse::from)
                .orElseThrow(() -> new OrderExceptions.NotFoundException("Order not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> byCustomer(UUID customerId) {
        return orders.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(OrderResponse::from).toList();
    }

    @Transactional
    public void handleInventoryRejected(OrderEvent event) {
        if (!markProcessed(event)) return;
        orders.findById(event.orderId()).ifPresent(order -> {
            if (order.cancel(event.reason() == null ? "Inventory rejected" : event.reason())) {
                orders.save(order);
                log.info("Order {} CANCELLED (inventory): {}", order.getId(), order.getFailureReason());
            }
        });
    }

    @Transactional
    public void handlePaymentSucceeded(OrderEvent event) {
        if (!markProcessed(event)) return;
        orders.findById(event.orderId()).ifPresent(order -> {
            if (order.confirm()) {
                orders.save(order);
                OrderEvent confirmed = event.withType("OrderConfirmed", null);
                outbox.save(new OutboxEvent(order.getId(), confirmed.eventType(), TOPIC_CONFIRMED,
                        codec.write(confirmed)));
                log.info("Order {} CONFIRMED", order.getId());
            }
        });
    }

    @Transactional
    public void handlePaymentFailed(OrderEvent event) {
        if (!markProcessed(event)) return;
        orders.findById(event.orderId()).ifPresent(order -> {
            String reason = event.reason() == null ? "Payment failed" : event.reason();
            if (order.cancel(reason)) {
                orders.save(order);
                OrderEvent cancelled = event.withType("OrderCancelled", reason);
                outbox.save(new OutboxEvent(order.getId(), cancelled.eventType(), TOPIC_CANCELLED,
                        codec.write(cancelled)));
                log.info("Order {} CANCELLED (payment): {}", order.getId(), reason);
            }
        });
    }

    private boolean markProcessed(OrderEvent event) {
        if (processed.existsById(event.eventId())) {
            log.info("Duplicate {} {} ignored", event.eventType(), event.eventId());
            return false;
        }
        processed.save(new ProcessedEvent(event.eventId(), event.eventType()));
        return true;
    }

    private OrderEvent toEvent(Order order, String type, String reason) {
        List<OrderEvent.Item> items = order.getItems().stream()
                .map(item -> new OrderEvent.Item(item.getSku(), item.getProductName(),
                        item.getUnitPrice(), item.getQuantity()))
                .toList();
        return new OrderEvent(UUID.randomUUID(), type, Instant.now(), order.getId(), order.getCustomerId(),
                order.getTotalAmount(), order.getCurrency(), order.getPaymentMethod().name(),
                order.isSimulatePaymentFailure(), items, reason);
    }
}
