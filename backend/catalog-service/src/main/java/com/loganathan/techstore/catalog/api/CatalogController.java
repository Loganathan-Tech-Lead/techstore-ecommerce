package com.loganathan.techstore.catalog.api;

import com.loganathan.techstore.catalog.api.dto.ProductDtos.CategoryResponse;
import com.loganathan.techstore.catalog.api.dto.ProductDtos.CreateProductRequest;
import com.loganathan.techstore.catalog.api.dto.ProductDtos.PageResponse;
import com.loganathan.techstore.catalog.api.dto.ProductDtos.ProductResponse;
import com.loganathan.techstore.catalog.service.CatalogService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CatalogController {
    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/products")
    public PageResponse<ProductResponse> products(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 60);
        return service.search(search, category, PageRequest.of(safePage, safeSize, parseSort(sort)));
    }

    @GetMapping("/products/{slug}")
    public ProductResponse product(@PathVariable String slug) {
        return service.getBySlug(slug);
    }

    /** Demo/admin endpoint. Authentication and authorization arrive with Supabase in Phase 3. */
    @PostMapping("/products")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/products/" + created.slug())).body(created);
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return service.listCategories();
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",", 2);
        String property = switch (parts[0]) {
            case "price", "name", "rating", "createdAt" -> parts[0];
            default -> "createdAt";
        };
        Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, property);
    }
}
