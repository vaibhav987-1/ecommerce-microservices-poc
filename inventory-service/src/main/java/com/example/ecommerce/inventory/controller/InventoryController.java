package com.example.ecommerce.inventory.controller;

import com.example.ecommerce.inventory.dto.InventoryDtos.*;
import com.example.ecommerce.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService s) {
        service = s;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response create(@Valid @RequestBody CreateRequest r) {
        return service.create(r);
    }

    @GetMapping("/{productId}")
    public Response get(@PathVariable Long productId) {
        return service.get(productId);
    }

    @PostMapping("/reserve")
    public Response reserve(@Valid @RequestBody ReservationRequest r) {
        return service.reserve(r);
    }

    @PostMapping("/release/{orderId}")
    public Response release(@PathVariable Long orderId) {
        return service.release(orderId);
    }
}
