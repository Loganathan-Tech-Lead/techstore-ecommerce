package com.loganathan.techstore.inventory.api.dto;

import com.loganathan.techstore.inventory.domain.InventoryItem;

public final class InventoryDtos {
    private InventoryDtos() { }

    public record StockResponse(String sku, String productName, int availableQuantity, int reservedQuantity) {
        public static StockResponse from(InventoryItem item) {
            return new StockResponse(item.getSku(), item.getProductName(),
                    item.getAvailableQuantity(), item.getReservedQuantity());
        }
    }
}
