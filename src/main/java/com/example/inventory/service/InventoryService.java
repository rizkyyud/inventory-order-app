package com.example.inventory.service;

import com.example.inventory.dto.response.PageResponse;
import com.example.inventory.dto.request.InventoryRequest;
import com.example.inventory.dto.response.InventoryResponse;
import com.example.inventory.exception.BadRequestException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Inventory;
import com.example.inventory.model.InventoryType;
import com.example.inventory.model.Item;
import com.example.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ItemService itemService;
    private final StockService stockService;

    public PageResponse<InventoryResponse> findAll(int page, int size) {
        Page<Inventory> data = inventoryRepository.findAll(PageRequest.of(page, size, Sort.by("id").ascending()));
        return new PageResponse<>(
                data.getContent().stream().map(this::toResponse).toList(),
                data.getNumber(), data.getSize(), data.getTotalElements(), data.getTotalPages(), data.isLast()
        );
    }

    public InventoryResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public InventoryResponse create(InventoryRequest request) {
        Item item = itemService.getEntity(request.getItemId());
        validateEnoughStockForInventoryCreate(item.getId(), request.getQty(), request.getType());
        Inventory inventory = Inventory.builder()
                .item(item)
                .qty(request.getQty())
                .type(request.getType())
                .build();
        return toResponse(inventoryRepository.save(inventory));
    }

    public InventoryResponse update(Long id, InventoryRequest request) {
        Inventory inventory = getEntity(id);
        Item item = itemService.getEntity(request.getItemId());
        validateEnoughStockForInventoryUpdate(item.getId(), id, request.getQty(), request.getType());
        inventory.setItem(item);
        inventory.setQty(request.getQty());
        inventory.setType(request.getType());
        return toResponse(inventoryRepository.save(inventory));
    }

    public void delete(Long id) {
        Inventory inventory = getEntity(id);
        if (inventory.getType() == InventoryType.T) {
            long remainingWithoutThisRecord = stockService.getRemainingStockExcludingInventory(inventory.getItem().getId(), id);
            if (remainingWithoutThisRecord < 0) {
                throw new BadRequestException("Cannot delete this top up inventory because current stock would become negative");
            }
        }
        inventoryRepository.delete(inventory);
    }

    public Inventory getEntity(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Inventory not found with id " + id));
    }

    private void validateEnoughStockForInventoryCreate(Long itemId, Integer qty, InventoryType type) {
        if (type == InventoryType.W) {
            long remaining = stockService.getRemainingStock(itemId);
            if (remaining < qty) {
                throw new BadRequestException("Insufficient stock for withdrawal. Remaining stock: " + remaining);
            }
        }
    }

    private void validateEnoughStockForInventoryUpdate(Long itemId, Long inventoryId, Integer qty, InventoryType type) {
        if (type == InventoryType.W) {
            long remaining = stockService.getRemainingStockExcludingInventory(itemId, inventoryId);
            if (remaining < qty) {
                throw new BadRequestException("Insufficient stock for withdrawal. Remaining stock: " + remaining);
            }
        }
    }

    private InventoryResponse toResponse(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getItem().getId(),
                inventory.getItem().getName(),
                inventory.getQty(),
                inventory.getType(),
                stockService.getRemainingStock(inventory.getItem().getId())
        );
    }
}
