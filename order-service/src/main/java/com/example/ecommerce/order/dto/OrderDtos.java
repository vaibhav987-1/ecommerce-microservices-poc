package com.example.ecommerce.order.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public class OrderDtos {
    public record CreateRequest(@NotNull Long productId, @Min(1) int quantity,
                                @NotNull @DecimalMin("0.01") BigDecimal amount, boolean simulatePaymentFailure) {
    }

    public record ItemResponse(Long itemId, Long productId, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
    }

    public record Response(Long orderId, Long productId, int quantity, BigDecimal amount, String status, String message,
                           String failureReason, List<ItemResponse> items) {
    }
}
