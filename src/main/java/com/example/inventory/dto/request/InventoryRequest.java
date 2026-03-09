package com.example.inventory.dto.request;

import com.example.inventory.model.InventoryType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryRequest {
    @NotNull(message = "itemId is required")
    private Long itemId;

    @NotNull(message = "qty is required")
    @Min(value = 1, message = "qty must be at least 1")
    private Integer qty;

    @NotNull(message = "type is required")
    private InventoryType type;
}
