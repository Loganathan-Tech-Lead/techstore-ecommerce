package com.loganathan.techstore.order.api.dto;

import com.loganathan.techstore.order.domain.Order;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class OrderDtos {
    private OrderDtos() { }

    public record OrderItemRequest(
            @NotBlank @Size(max = 60) String sku,
            @NotBlank @Size(max = 180) String name,
            @NotNull @DecimalMin(value = "0.01") BigDecimal unitPrice,
            @Min(1) @Max(99) int quantity) { }

    /**
     * Demo checkout request. Item prices are client snapshots validated &gt; 0;
     * Phase 3 hardening re-verifies them against Catalog Service.
     * simulatePaymentFailure is a demo switch that makes the test payment fail
     * so the saga compensation path can be shown.
     */
    public record CreateOrderRequest(
            @NotNull UUID customerId,
            @NotEmpty @Valid List<OrderItemRequest> items,
            @NotNull Order.PaymentMethod paymentMethod,
            boolean simulatePaymentFailure,
            @Size(max = 3) String currency) { }

    public record OrderItemResponse(String sku, String name, BigDecimal unitPrice, int quantity,
                                    BigDecimal lineTotal) { }

    public record OrderResponse(UUID id, UUID customerId, String status, String paymentMethod,
                                BigDecimal totalAmount, String currency, String failureReason,
                                List<OrderItemResponse> items, Instant createdAt, Instant updatedAt) {
        public static OrderResponse from(Order order) {
            List<OrderItemResponse> items = order.getItems().stream()
                    .map(item -> new OrderItemResponse(item.getSku(), item.getProductName(), item.getUnitPrice(),
                            item.getQuantity(),
                            item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))))
                    .toList();
            return new OrderResponse(order.getId(), order.getCustomerId(), order.getStatus().name(),
                    order.getPaymentMethod().name(), order.getTotalAmount(), order.getCurrency(),
                    order.getFailureReason(), items, order.getCreatedAt(), order.getUpdatedAt());
        }
    }
}
