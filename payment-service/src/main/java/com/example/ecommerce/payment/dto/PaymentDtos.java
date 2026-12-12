package com.example.ecommerce.payment.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class PaymentDtos {
    public record Request(@NotNull Long orderId, @NotNull @DecimalMin("0.01") BigDecimal amount,
                          boolean simulatePaymentFailure) {
    }

    public record Response(Long paymentId, Long orderId, BigDecimal amount, String status, String message) {
    }
}
