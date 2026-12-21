package com.loganathan.techstore.cart.repository;

import com.loganathan.techstore.cart.domain.Cart;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, UUID> {
    Optional<Cart> findByOwnerId(String ownerId);
}
