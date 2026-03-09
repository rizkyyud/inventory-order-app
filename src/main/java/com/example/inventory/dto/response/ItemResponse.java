package com.example.inventory.dto.response;

import java.math.BigDecimal;

public record ItemResponse(Long id, String name, BigDecimal price, Long remainingStock) {
}
