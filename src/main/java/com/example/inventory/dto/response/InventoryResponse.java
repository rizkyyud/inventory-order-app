package com.example.inventory.dto.response;

import com.example.inventory.model.InventoryType;

public record InventoryResponse(Long id, Long itemId, String itemName, Integer qty, InventoryType type, Long remainingStock) {
}
