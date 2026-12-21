package com.loganathan.techstore.payment.api;

import com.loganathan.techstore.payment.api.dto.PaymentDtos.PaymentResponse;
import com.loganathan.techstore.payment.service.PaymentService;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) { this.service = service; }

    @GetMapping("/order/{orderId}")
    PaymentResponse byOrder(@PathVariable UUID orderId) { return service.byOrder(orderId); }
}
