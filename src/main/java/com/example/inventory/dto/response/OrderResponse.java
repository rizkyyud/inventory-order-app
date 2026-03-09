package com.example.inventory.dto.response;

import java.math.BigDecimal;

public record OrderResponse(Long id, String orderNo, Long itemId, String itemName, Integer qty, BigDecimal price, Long remainingStock) {
}
