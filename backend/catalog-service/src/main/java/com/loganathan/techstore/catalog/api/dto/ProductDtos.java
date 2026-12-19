package com.loganathan.techstore.catalog.api.dto;

import com.loganathan.techstore.catalog.domain.Category;
import com.loganathan.techstore.catalog.domain.Product;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ProductDtos {
    private ProductDtos() {
    }

    public record CategoryResponse(UUID id, String slug, String name, String description) {
        public static CategoryResponse from(Category category) {
            return new CategoryResponse(category.getId(), category.getSlug(), category.getName(), category.getDescription());
        }
    }

    public record ProductResponse(
            UUID id, String sku, String slug, String name, String brand, String description,
            BigDecimal price, BigDecimal compareAtPrice, String currency, int stockQuantity,
            boolean inStock, BigDecimal rating, String imageUrl, CategoryResponse category,
            Instant createdAt, Instant updatedAt) {
        public static ProductResponse from(Product product) {
            return new ProductResponse(
                    product.getId(), product.getSku(), product.getSlug(), product.getName(), product.getBrand(),
                    product.getDescription(), product.getPrice(), product.getCompareAtPrice(), product.getCurrency(),
                    product.getStockQuantity(), product.getStockQuantity() > 0, product.getRating(),
                    product.getImageUrl(), CategoryResponse.from(product.getCategory()),
                    product.getCreatedAt(), product.getUpdatedAt());
        }
    }

    public record CreateProductRequest(
            @NotBlank @Size(max = 60) String sku,
            @NotBlank @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$") @Size(max = 160) String slug,
            @NotBlank @Size(max = 180) String name,
            @NotBlank @Size(max = 100) String brand,
            @NotBlank @Size(max = 2000) String description,
            @NotNull @DecimalMin("0.01") BigDecimal price,
            @DecimalMin("0.01") BigDecimal compareAtPrice,
            @Pattern(regexp = "^[A-Z]{3}$") String currency,
            @Min(0) @Max(100000) int stockQuantity,
            @DecimalMin("0.0") @DecimalMax("5.0") BigDecimal rating,
            @Size(max = 1000) String imageUrl,
            @NotBlank String categorySlug) {
    }

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    }
}
