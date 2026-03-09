package com.example.inventory.controller;

import com.example.inventory.dto.response.ApiResponse;
import com.example.inventory.dto.response.PageResponse;
import com.example.inventory.dto.request.OrderRequest;
import com.example.inventory.dto.response.OrderResponse;
import com.example.inventory.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public ApiResponse<PageResponse<OrderResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.<PageResponse<OrderResponse>>builder()
                .message("Orders fetched successfully")
                .data(orderService.findAll(page, size))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> findById(@PathVariable Long id) {
        return ApiResponse.<OrderResponse>builder()
                .message("Order fetched successfully")
                .data(orderService.findById(id))
                .build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderResponse> create(@Valid @RequestBody OrderRequest request) {
        return ApiResponse.<OrderResponse>builder()
                .message("Order created successfully")
                .data(orderService.create(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<OrderResponse> update(@PathVariable Long id, @Valid @RequestBody OrderRequest request) {
        return ApiResponse.<OrderResponse>builder()
                .message("Order updated successfully")
                .data(orderService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ApiResponse.<Void>builder().message("Order deleted successfully").build();
    }
}
