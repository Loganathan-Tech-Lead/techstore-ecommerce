package com.loganathan.techstore.inventory.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "inventory_items")
public class InventoryItem {
    @Id
    @Column(length = 60)
    private String sku;

    @Column(name = "product_name", nullable = false, length = 180)
    private String productName;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    @Column(nullable = false)
    private Instant updatedAt;

    protected InventoryItem() { }

    public InventoryItem(String sku, String productName, int availableQuantity) {
        this.sku = sku;
        this.productName = productName;
        this.availableQuantity = availableQuantity;
    }

    @PrePersist
    @PreUpdate
    void touch() { updatedAt = Instant.now(); }

    public boolean canReserve(int quantity) { return availableQuantity >= quantity; }

    public void reserve(int quantity) {
        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    public void release(int quantity) {
        reservedQuantity -= quantity;
        availableQuantity += quantity;
    }

    public String getSku() { return sku; }
    public String getProductName() { return productName; }
    public int getAvailableQuantity() { return availableQuantity; }
    public int getReservedQuantity() { return reservedQuantity; }
    public Instant getUpdatedAt() { return updatedAt; }
}
