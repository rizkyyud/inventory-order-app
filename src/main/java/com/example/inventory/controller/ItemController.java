package com.example.inventory.controller;

import com.example.inventory.dto.response.ApiResponse;
import com.example.inventory.dto.response.PageResponse;
import com.example.inventory.dto.request.ItemRequest;
import com.example.inventory.dto.response.ItemResponse;
import com.example.inventory.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping
    public ApiResponse<PageResponse<ItemResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean includeStock
    ) {
        return ApiResponse.<PageResponse<ItemResponse>>builder()
                .message("Items fetched successfully")
                .data(itemService.findAll(page, size, includeStock))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<ItemResponse> findById(@PathVariable Long id,
                                              @RequestParam(defaultValue = "true") boolean includeStock) {
        return ApiResponse.<ItemResponse>builder()
                .message("Item fetched successfully")
                .data(itemService.findById(id, includeStock))
                .build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ItemResponse> create(@Valid @RequestBody ItemRequest request) {
        return ApiResponse.<ItemResponse>builder()
                .message("Item created successfully")
                .data(itemService.create(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<ItemResponse> update(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return ApiResponse.<ItemResponse>builder()
                .message("Item updated successfully")
                .data(itemService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        itemService.delete(id);
        return ApiResponse.<Void>builder().message("Item deleted successfully").build();
    }
}
