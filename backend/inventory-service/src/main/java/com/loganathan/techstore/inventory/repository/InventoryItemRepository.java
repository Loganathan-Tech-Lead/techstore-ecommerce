package com.loganathan.techstore.inventory.repository;

import com.loganathan.techstore.inventory.domain.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, String> { }
