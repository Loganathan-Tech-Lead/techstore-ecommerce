package com.loganathan.techstore.catalog.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.loganathan.techstore.catalog.api.dto.ProductDtos.CreateProductRequest;
import com.loganathan.techstore.catalog.repository.CategoryRepository;
import com.loganathan.techstore.catalog.repository.ProductRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CatalogServiceTest {
    private final ProductRepository products = mock(ProductRepository.class);
    private final CategoryRepository categories = mock(CategoryRepository.class);
    private final CatalogService service = new CatalogService(products, categories);

    @Test
    void rejectsDuplicateSku() {
        CreateProductRequest request = new CreateProductRequest(
                "SKU-1", "demo-product", "Demo", "Brand", "Description",
                new BigDecimal("999"), null, "INR", 10, new BigDecimal("4.5"),
                null, "accessories");
        when(products.existsBySkuIgnoreCase("SKU-1")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(CatalogExceptions.ConflictException.class)
                .hasMessageContaining("SKU already exists");
    }

    @Test
    void reportsMissingProduct() {
        when(products.findBySlugAndActiveTrue("missing")).thenReturn(java.util.Optional.empty());
        assertThatThrownBy(() -> service.getBySlug("missing"))
                .isInstanceOf(CatalogExceptions.NotFoundException.class);
        assertThat(true).isTrue();
    }
}
