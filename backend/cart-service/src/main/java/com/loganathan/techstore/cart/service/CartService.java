package com.loganathan.techstore.cart.service;

import com.loganathan.techstore.cart.api.dto.CartDtos.AddItemRequest;
import com.loganathan.techstore.cart.api.dto.CartDtos.CartResponse;
import com.loganathan.techstore.cart.domain.Cart;
import com.loganathan.techstore.cart.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
    private final CartRepository carts;

    public CartService(CartRepository carts) { this.carts = carts; }

    @Transactional
    public CartResponse getOrCreate(String ownerId) {
        return CartResponse.from(load(ownerId));
    }

    @Transactional
    public CartResponse addItem(String ownerId, AddItemRequest request) {
        Cart cart = load(ownerId);
        cart.addItem(request.sku().trim(), request.productName().trim(), request.unitPrice(),
                request.currency(), request.quantity());
        return CartResponse.from(carts.save(cart));
    }

    @Transactional
    public CartResponse updateItem(String ownerId, String sku, int quantity) {
        Cart cart = load(ownerId);
        if (!cart.updateQuantity(sku, quantity)) {
            throw new CartExceptions.NotFoundException("SKU not in cart: " + sku);
        }
        return CartResponse.from(carts.save(cart));
    }

    @Transactional
    public CartResponse removeItem(String ownerId, String sku) {
        Cart cart = load(ownerId);
        if (!cart.removeItem(sku)) {
            throw new CartExceptions.NotFoundException("SKU not in cart: " + sku);
        }
        return CartResponse.from(carts.save(cart));
    }

    @Transactional
    public CartResponse clear(String ownerId) {
        Cart cart = load(ownerId);
        cart.clear();
        return CartResponse.from(carts.save(cart));
    }

    private Cart load(String ownerId) {
        String owner = ownerId == null ? "" : ownerId.trim();
        if (owner.isBlank() || owner.length() > 120) {
            throw new CartExceptions.ConflictException("ownerId must be 1-120 characters");
        }
        return carts.findByOwnerId(owner).orElseGet(() -> carts.save(new Cart(owner)));
    }
}
