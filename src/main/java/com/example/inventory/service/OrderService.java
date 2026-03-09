package com.example.inventory.service;

import com.example.inventory.dto.response.PageResponse;
import com.example.inventory.dto.request.OrderRequest;
import com.example.inventory.dto.response.OrderResponse;
import com.example.inventory.exception.BadRequestException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Item;
import com.example.inventory.model.OrderEntity;
import com.example.inventory.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ItemService itemService;
    private final StockService stockService;

    public PageResponse<OrderResponse> findAll(int page, int size) {
        Page<OrderEntity> data = orderRepository.findAll(PageRequest.of(page, size, Sort.by("id").ascending()));
        return new PageResponse<>(
                data.getContent().stream().map(this::toResponse).toList(),
                data.getNumber(), data.getSize(), data.getTotalElements(), data.getTotalPages(), data.isLast()
        );
    }

    public OrderResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public OrderResponse create(OrderRequest request) {
        orderRepository.findByOrderNo(request.getOrderNo()).ifPresent(existing -> {
            throw new BadRequestException("Order no already exists: " + request.getOrderNo());
        });
        Item item = itemService.getEntity(request.getItemId());
        long remaining = stockService.getRemainingStock(item.getId());
        if (remaining < request.getQty()) {
            throw new BadRequestException("Insufficient stock. Remaining stock: " + remaining);
        }
        OrderEntity order = OrderEntity.builder()
                .orderNo(request.getOrderNo())
                .item(item)
                .qty(request.getQty())
                .price(request.getPrice())
                .build();
        return toResponse(orderRepository.save(order));
    }

    public OrderResponse update(Long id, OrderRequest request) {
        OrderEntity order = getEntity(id);
        orderRepository.findByOrderNo(request.getOrderNo())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Order no already exists: " + request.getOrderNo());
                });

        Item item = itemService.getEntity(request.getItemId());
        long remaining = stockService.getRemainingStockExcludingOrder(item.getId(), id);
        if (remaining < request.getQty()) {
            throw new BadRequestException("Insufficient stock. Remaining stock: " + remaining);
        }

        order.setOrderNo(request.getOrderNo());
        order.setItem(item);
        order.setQty(request.getQty());
        order.setPrice(request.getPrice());
        return toResponse(orderRepository.save(order));
    }

    public void delete(Long id) {
        orderRepository.delete(getEntity(id));
    }

    private OrderEntity getEntity(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found with id " + id));
    }

    private OrderResponse toResponse(OrderEntity order) {
        return new OrderResponse(
                order.getId(),
                order.getOrderNo(),
                order.getItem().getId(),
                order.getItem().getName(),
                order.getQty(),
                order.getPrice(),
                stockService.getRemainingStock(order.getItem().getId())
        );
    }
}
