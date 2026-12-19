package com.loganathan.techstore.catalog.repository;

import com.loganathan.techstore.catalog.domain.Product;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlugAndActiveTrue(String slug);
    boolean existsBySkuIgnoreCase(String sku);
    boolean existsBySlugIgnoreCase(String slug);
}
