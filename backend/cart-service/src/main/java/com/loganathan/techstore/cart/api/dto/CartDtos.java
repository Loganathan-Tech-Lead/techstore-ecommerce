package com.loganathan.techstore.cart.api.dto;

import com.loganathan.techstore.cart.domain.Cart;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public final class CartDtos {
    private CartDtos() { }

    public record AddItemRequest(
            @NotBlank @Size(max = 60) String sku,
            @NotBlank @Size(max = 180) String productName,
            @NotNull @DecimalMin(value = "0.01") BigDecimal unitPrice,
            @Size(max = 3) String currency,
            @Min(1) @Max(99) int quantity) { }

    public record UpdateItemRequest(@Min(1) @Max(99) int quantity) { }

    public record CartItemResponse(String sku, String productName, BigDecimal unitPrice,
                                   String currency, int quantity, BigDecimal lineTotal) { }

    public record CartResponse(String ownerId, List<CartItemResponse> items, int itemCount,
                               BigDecimal subtotal, String currency) {
        public static CartResponse from(Cart cart) {
            List<CartItemResponse> items = cart.getItems().stream()
                    .map(item -> new CartItemResponse(item.getSku(), item.getProductName(), item.getUnitPrice(),
                            item.getCurrency(), item.getQuantity(),
                            item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))))
                    .toList();
            String currency = items.isEmpty() ? "INR" : items.get(0).currency();
            return new CartResponse(cart.getOwnerId(), items, cart.itemCount(), cart.subtotal(), currency);
        }
    }
}
