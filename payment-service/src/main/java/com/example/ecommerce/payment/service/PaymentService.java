package com.example.ecommerce.payment.service;

import com.example.ecommerce.payment.dto.PaymentDtos.*;
import com.example.ecommerce.payment.entity.Payment;
import com.example.ecommerce.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentService {
    private final PaymentRepository repo;

    public PaymentService(PaymentRepository r) {
        repo = r;
    }

    @Transactional
    public Response process(Request req) {
        var existing = repo.findByOrderId(req.orderId());
        if (existing.isPresent()) return dto(existing.get(), "Existing payment returned (idempotent order check)");
        String status = req.simulatePaymentFailure() ? "FAILED" : "SUCCESS";
        Payment p = repo.save(new Payment(req.orderId(), req.amount(), status));
        return dto(p, req.simulatePaymentFailure() ? "Payment declined (simulated)" : "Payment processed successfully");
    }

    @Transactional
    public Response refund(Long orderId) {
        Payment p = repo.findByOrderId(orderId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        if (p.getStatus().equals("REFUNDED")) return dto(p, "Already refunded");
        if (!p.getStatus().equals("SUCCESS"))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only successful payments can be refunded");
        p.setStatus("REFUNDED");
        return dto(repo.save(p), "Refund completed");
    }

    @Transactional(readOnly = true)
    public Response get(Long id) {
        Payment p = repo.findByOrderId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        return dto(p, "Payment found");
    }

    private Response dto(Payment p, String m) {
        return new Response(p.getId(), p.getOrderId(), p.getAmount(), p.getStatus(), m);
    }
}
