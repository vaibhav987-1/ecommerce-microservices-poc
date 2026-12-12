package com.example.ecommerce.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "inventory-service", url = "${clients.inventory.url}")
public interface InventoryClient {
    @PostMapping("/inventory/reserve")
    Object reserve(@RequestBody InventoryReservationRequest request);

    @PostMapping("/inventory/release/{orderId}")
    Object release(@PathVariable("orderId") Long orderId);

    record InventoryReservationRequest(Long orderId, Long productId, int quantity) {
    }
}
