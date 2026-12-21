package com.loganathan.techstore.cart.api;

import com.loganathan.techstore.cart.api.dto.CartDtos.AddItemRequest;
import com.loganathan.techstore.cart.api.dto.CartDtos.CartResponse;
import com.loganathan.techstore.cart.api.dto.CartDtos.UpdateItemRequest;
import com.loganathan.techstore.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {
    private final CartService service;

    public CartController(CartService service) { this.service = service; }

    @GetMapping("/{ownerId}")
    CartResponse get(@PathVariable String ownerId) { return service.getOrCreate(ownerId); }

    @PostMapping("/{ownerId}/items")
    CartResponse add(@PathVariable String ownerId, @Valid @RequestBody AddItemRequest request) {
        return service.addItem(ownerId, request);
    }

    @PutMapping("/{ownerId}/items/{sku}")
    CartResponse update(@PathVariable String ownerId, @PathVariable String sku,
                        @Valid @RequestBody UpdateItemRequest request) {
        return service.updateItem(ownerId, sku, request.quantity());
    }

    @DeleteMapping("/{ownerId}/items/{sku}")
    CartResponse remove(@PathVariable String ownerId, @PathVariable String sku) {
        return service.removeItem(ownerId, sku);
    }

    @DeleteMapping("/{ownerId}")
    CartResponse clear(@PathVariable String ownerId) { return service.clear(ownerId); }
}
