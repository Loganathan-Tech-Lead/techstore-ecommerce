package com.loganathan.techstore.cart.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.loganathan.techstore.cart.api.dto.CartDtos.AddItemRequest;
import com.loganathan.techstore.cart.api.dto.CartDtos.CartResponse;
import com.loganathan.techstore.cart.domain.Cart;
import com.loganathan.techstore.cart.repository.CartRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CartServiceTest {
    private final CartRepository carts = mock(CartRepository.class);
    private final CartService service = new CartService(carts);

    @Test
    void addingSameSkuMergesQuantityAndTotals() {
        Cart cart = new Cart("guest-1");
        when(carts.findByOwnerId("guest-1")).thenReturn(Optional.of(cart));
        when(carts.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.addItem("guest-1", new AddItemRequest("ACC-MOUSE-PRO", "Mouse",
                new BigDecimal("3999"), "INR", 1));
        CartResponse response = service.addItem("guest-1", new AddItemRequest("ACC-MOUSE-PRO", "Mouse",
                new BigDecimal("3999"), "INR", 2));

        assertThat(response.items()).hasSize(1);
        assertThat(response.itemCount()).isEqualTo(3);
        assertThat(response.subtotal()).isEqualByComparingTo("11997");
    }

    @Test
    void removingMissingSkuIsNotFound() {
        when(carts.findByOwnerId("guest-1")).thenReturn(Optional.of(new Cart("guest-1")));
        assertThatThrownBy(() -> service.removeItem("guest-1", "NOPE"))
                .isInstanceOf(CartExceptions.NotFoundException.class);
    }
}
