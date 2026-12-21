package com.loganathan.techstore.order.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {
    public enum Status { PENDING, CONFIRMED, CANCELLED }
    public enum PaymentMethod { UPI_TEST, CARD_TEST, COD }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @Column(name = "simulate_payment_failure", nullable = false)
    private boolean simulatePaymentFailure;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Order() { }

    public Order(UUID customerId, PaymentMethod paymentMethod, boolean simulatePaymentFailure, String currency) {
        this.customerId = customerId;
        this.paymentMethod = paymentMethod;
        this.simulatePaymentFailure = simulatePaymentFailure;
        if (currency != null) this.currency = currency;
        this.totalAmount = BigDecimal.ZERO;
    }

    @PrePersist
    void onCreate() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }

    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }

    public void addItem(String sku, String productName, BigDecimal unitPrice, int quantity) {
        items.add(new OrderItem(this, sku, productName, unitPrice, quantity));
        totalAmount = totalAmount.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    /** @return true if this call moved the order to CONFIRMED. */
    public boolean confirm() {
        if (status != Status.PENDING) return false;
        status = Status.CONFIRMED;
        return true;
    }

    /** @return true if this call moved the order to CANCELLED. */
    public boolean cancel(String reason) {
        if (status != Status.PENDING) return false;
        status = Status.CANCELLED;
        failureReason = reason;
        return true;
    }

    public UUID getId() { return id; }
    public UUID getCustomerId() { return customerId; }
    public Status getStatus() { return status; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public boolean isSimulatePaymentFailure() { return simulatePaymentFailure; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getCurrency() { return currency; }
    public String getFailureReason() { return failureReason; }
    public List<OrderItem> getItems() { return items; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
