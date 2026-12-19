package com.loganathan.techstore.catalog.service;

import com.loganathan.techstore.catalog.api.dto.ProductDtos.CategoryResponse;
import com.loganathan.techstore.catalog.api.dto.ProductDtos.CreateProductRequest;
import com.loganathan.techstore.catalog.api.dto.ProductDtos.PageResponse;
import com.loganathan.techstore.catalog.api.dto.ProductDtos.ProductResponse;
import com.loganathan.techstore.catalog.domain.Category;
import com.loganathan.techstore.catalog.domain.Product;
import com.loganathan.techstore.catalog.repository.CategoryRepository;
import com.loganathan.techstore.catalog.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {
    private final ProductRepository products;
    private final CategoryRepository categories;

    public CatalogService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String search, String categorySlug, Pageable pageable) {
        Specification<Product> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("brand")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)));
            }
            if (categorySlug != null && !categorySlug.isBlank()) {
                predicates.add(cb.equal(root.join("category").get("slug"), categorySlug.trim().toLowerCase()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Page<Product> page = products.findAll(specification, pageable);
        return new PageResponse<>(page.getContent().stream().map(ProductResponse::from).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ProductResponse getBySlug(String slug) {
        return products.findBySlugAndActiveTrue(slug)
                .map(ProductResponse::from)
                .orElseThrow(() -> new CatalogExceptions.NotFoundException("Product not found: " + slug));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categories.findAll().stream().map(CategoryResponse::from).toList();
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        if (products.existsBySkuIgnoreCase(request.sku())) {
            throw new CatalogExceptions.ConflictException("SKU already exists: " + request.sku());
        }
        if (products.existsBySlugIgnoreCase(request.slug())) {
            throw new CatalogExceptions.ConflictException("Slug already exists: " + request.slug());
        }
        Category category = categories.findBySlug(request.categorySlug())
                .orElseThrow(() -> new CatalogExceptions.NotFoundException("Category not found: " + request.categorySlug()));
        Product product = new Product(
                request.sku(), request.slug(), request.name(), request.brand(), request.description(),
                request.price(), request.compareAtPrice(),
                request.currency() == null ? "INR" : request.currency(),
                request.stockQuantity(),
                request.rating() == null ? BigDecimal.ZERO : request.rating(),
                request.imageUrl(), category);
        return ProductResponse.from(products.save(product));
    }
}
