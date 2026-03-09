package com.example.inventory.controller;

import com.example.inventory.dto.response.ApiResponse;
import com.example.inventory.dto.response.PageResponse;
import com.example.inventory.dto.request.InventoryRequest;
import com.example.inventory.dto.response.InventoryResponse;
import com.example.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ApiResponse<PageResponse<InventoryResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.<PageResponse<InventoryResponse>>builder()
                .message("Inventories fetched successfully")
                .data(inventoryService.findAll(page, size))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<InventoryResponse> findById(@PathVariable Long id) {
        return ApiResponse.<InventoryResponse>builder()
                .message("Inventory fetched successfully")
                .data(inventoryService.findById(id))
                .build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<InventoryResponse> create(@Valid @RequestBody InventoryRequest request) {
        return ApiResponse.<InventoryResponse>builder()
                .message("Inventory created successfully")
                .data(inventoryService.create(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<InventoryResponse> update(@PathVariable Long id, @Valid @RequestBody InventoryRequest request) {
        return ApiResponse.<InventoryResponse>builder()
                .message("Inventory updated successfully")
                .data(inventoryService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        inventoryService.delete(id);
        return ApiResponse.<Void>builder().message("Inventory deleted successfully").build();
    }
}
