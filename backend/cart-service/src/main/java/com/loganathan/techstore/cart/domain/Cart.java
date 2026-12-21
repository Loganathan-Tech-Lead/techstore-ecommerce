package com.loganathan.techstore.cart.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "carts")
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Customer UUID as text, or a guest id such as "guest-123". */
    @Column(name = "owner_id", nullable = false, unique = true, length = 120)
    private String ownerId;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CartItem> items = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Cart() { }

    public Cart(String ownerId) { this.ownerId = ownerId; }

    @PrePersist
    void onCreate() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }

    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }

    public void addItem(String sku, String productName, BigDecimal unitPrice, String currency, int quantity) {
        for (CartItem item : items) {
            if (item.getSku().equalsIgnoreCase(sku)) {
                item.increase(quantity, productName, unitPrice, currency);
                return;
            }
        }
        items.add(new CartItem(this, sku, productName, unitPrice, currency, quantity));
    }

    public boolean updateQuantity(String sku, int quantity) {
        for (CartItem item : items) {
            if (item.getSku().equalsIgnoreCase(sku)) {
                item.setQuantity(quantity);
                return true;
            }
        }
        return false;
    }

    public boolean removeItem(String sku) {
        return items.removeIf(item -> item.getSku().equalsIgnoreCase(sku));
    }

    public void clear() { items.clear(); }

    public int itemCount() { return items.stream().mapToInt(CartItem::getQuantity).sum(); }

    public BigDecimal subtotal() {
        return items.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public List<CartItem> getItems() { return items; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
