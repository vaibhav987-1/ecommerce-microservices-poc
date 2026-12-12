package com.example.ecommerce.order.service;

import com.example.ecommerce.order.client.*;
import com.example.ecommerce.order.dto.OrderDtos.*;
import com.example.ecommerce.order.entity.Order;
import com.example.ecommerce.order.repository.OrderRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final InventoryClient inventory;
    private final PaymentClient payment;

    public OrderService(OrderRepository o, InventoryClient i, PaymentClient p) {
        orders = o;
        inventory = i;
        payment = p;
    }

    public Response create(CreateRequest req) {
        Order order = orders.save(new Order(req.productId(), req.quantity(), req.amount()));
        boolean reserved = false;
        try {
            inventory.reserve(new InventoryClient.InventoryReservationRequest(order.getId(), req.productId(), req.quantity()));
            reserved = true;
            var result = payment.process(new PaymentClient.PaymentRequest(order.getId(), req.amount(), req.simulatePaymentFailure()));
            if (!"SUCCESS".equalsIgnoreCase(result.status())) throw new IllegalStateException(result.message());
            setStatus(order.getId(), "CONFIRMED", null);
            return get(order.getId(), "Order placed successfully");
        } catch (Exception ex) {
            String reason = message(ex);
            if (reserved) {
                try {
                    inventory.release(order.getId());
                } catch (Exception compensation) {
                    reason += " | Inventory compensation failed: " + message(compensation) + "; manual reconciliation required";
                }
            }
            setStatus(order.getId(), "FAILED", reason);
            return get(order.getId(), "Order failed; compensation was attempted");
        }
    }

    @Transactional
    public void setStatus(Long id, String status, String reason) {
        Order o = orders.findById(id).orElseThrow();
        o.setStatus(status);
        o.setFailureReason(reason);
        orders.save(o);
    }

    @Transactional(readOnly = true)
    public Response get(Long id) {
        return get(id, "Order found");
    }

    @Transactional(readOnly = true)
    public Response get(Long id, String msg) {
        Order o = orders.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        return new Response(o.getId(), o.getProductId(), o.getQuantity(), o.getAmount(), o.getStatus(), msg, o.getFailureReason(), o.getItems().stream().map(i -> new ItemResponse(i.getId(), i.getProductId(), i.getQuantity(), i.getUnitPrice(), i.getLineTotal())).toList());
    }

    private String message(Exception e) {
        if (e instanceof FeignException f) return "Downstream service call failed (HTTP " + f.status() + ")";
        return e.getMessage() == null ? "Unexpected error" : e.getMessage();
    }
}
