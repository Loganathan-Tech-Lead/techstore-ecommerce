package com.loganathan.techstore.payment.api.dto;

import com.loganathan.techstore.payment.domain.Payment;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class PaymentDtos {
    private PaymentDtos() { }

    public record PaymentResponse(UUID id, UUID orderId, UUID customerId, BigDecimal amount, String currency,
                                  String method, String status, String failureReason, String mode,
                                  Instant createdAt) {
        public static PaymentResponse from(Payment payment) {
            return new PaymentResponse(payment.getId(), payment.getOrderId(), payment.getCustomerId(),
                    payment.getAmount(), payment.getCurrency(), payment.getMethod(), payment.getStatus().name(),
                    payment.getFailureReason(), "TEST", payment.getCreatedAt());
        }
    }
}
