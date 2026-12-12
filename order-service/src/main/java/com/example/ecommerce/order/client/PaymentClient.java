package com.example.ecommerce.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "payment-service", url = "${clients.payment.url}")
public interface PaymentClient {
    @PostMapping("/payments/process")
    PaymentResponse process(@RequestBody PaymentRequest request);

    record PaymentRequest(Long orderId, BigDecimal amount, boolean simulatePaymentFailure) {
    }

    record PaymentResponse(Long paymentId, Long orderId, BigDecimal amount, String status, String message) {
    }
}
