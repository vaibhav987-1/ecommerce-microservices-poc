package com.example.ecommerce.order.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long productId;
    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private String status;
    private String failureReason;
    private LocalDateTime createdAt;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
    }

    public Order(Long p, int q, BigDecimal a) {
        productId = p;
        quantity = q;
        amount = a;
        status = "PENDING";
        createdAt = LocalDateTime.now();
        addItem(new OrderItem(p, q, a.divide(BigDecimal.valueOf(q), 2, java.math.RoundingMode.HALF_UP)));
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String s) {
        status = s;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String s) {
        failureReason = s;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}
