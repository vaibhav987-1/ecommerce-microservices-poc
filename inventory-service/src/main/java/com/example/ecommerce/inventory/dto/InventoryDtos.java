package com.example.ecommerce.inventory.dto;

import jakarta.validation.constraints.*;

public class InventoryDtos {
    public record CreateRequest(@NotNull Long productId, @Min(0) int availableQuantity) {
    }

    public record ReservationRequest(@NotNull Long orderId, @NotNull Long productId, @Min(1) int quantity) {
    }

    public record Response(Long productId, int availableQuantity, int reservedQuantity) {
    }
}
