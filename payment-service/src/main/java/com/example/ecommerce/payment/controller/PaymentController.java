package com.example.ecommerce.payment.controller;

import com.example.ecommerce.payment.dto.PaymentDtos.*;
import com.example.ecommerce.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService s) {
        service = s;
    }

    @PostMapping("/process")
    public Response process(@Valid @RequestBody Request r) {
        return service.process(r);
    }

    @PostMapping("/refund/{orderId}")
    public Response refund(@PathVariable Long orderId) {
        return service.refund(orderId);
    }

    @GetMapping("/order/{orderId}")
    public Response get(@PathVariable Long orderId) {
        return service.get(orderId);
    }
}
