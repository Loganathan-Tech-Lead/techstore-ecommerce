package com.loganathan.techstore.cart.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "cart_items", uniqueConstraints = @UniqueConstraint(columnNames = {"cart_id", "sku"}))
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @Column(nullable = false, length = 60)
    private String sku;

    @Column(name = "product_name", nullable = false, length = 180)
    private String productName;

    /**
     * Price snapshot supplied by the client at add-to-cart time (validated
     * &gt; 0). Phase 3 hardening: re-verify against Catalog Service before
     * accepting an order, so a tampered client cannot set its own price.
     */
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    @Column(nullable = false)
    private int quantity;

    protected CartItem() { }

    public CartItem(Cart cart, String sku, String productName, BigDecimal unitPrice, String currency, int quantity) {
        this.cart = cart;
        this.sku = sku;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.currency = currency == null ? "INR" : currency;
        this.quantity = quantity;
    }

    void increase(int by, String productName, BigDecimal unitPrice, String currency) {
        this.quantity += by;
        this.productName = productName;
        this.unitPrice = unitPrice;
        if (currency != null) this.currency = currency;
    }

    void setQuantity(int quantity) { this.quantity = quantity; }

    public UUID getId() { return id; }
    public String getSku() { return sku; }
    public String getProductName() { return productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getCurrency() { return currency; }
    public int getQuantity() { return quantity; }
}
