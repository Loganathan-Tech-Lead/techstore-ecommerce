package com.loganathan.techstore.inventory.api;

import com.loganathan.techstore.inventory.api.dto.InventoryDtos.StockResponse;
import com.loganathan.techstore.inventory.service.InventoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    @GetMapping
    List<StockResponse> all() { return service.allStock(); }

    @GetMapping("/{sku}")
    StockResponse stock(@PathVariable String sku) { return service.stock(sku); }
}
