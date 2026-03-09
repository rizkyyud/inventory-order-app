package com.example.inventory.service;

import com.example.inventory.model.InventoryType;
import com.example.inventory.repository.InventoryRepository;
import com.example.inventory.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockService {

    private final InventoryRepository inventoryRepository;
    private final OrderRepository orderRepository;

    public long getRemainingStock(Long itemId) {
        long topUp = inventoryRepository.sumQtyByItemIdAndType(itemId, InventoryType.T);
        long withdrawal = inventoryRepository.sumQtyByItemIdAndType(itemId, InventoryType.W);
        long ordered = orderRepository.sumQtyByItemId(itemId);
        return topUp - withdrawal - ordered;
    }

    public long getRemainingStockExcludingInventory(Long itemId, Long inventoryIdToExclude) {
        long topUp = inventoryRepository.sumQtyByItemIdAndTypeExcludingId(itemId, InventoryType.T, inventoryIdToExclude);
        long withdrawal = inventoryRepository.sumQtyByItemIdAndTypeExcludingId(itemId, InventoryType.W, inventoryIdToExclude);
        long ordered = orderRepository.sumQtyByItemId(itemId);
        return topUp - withdrawal - ordered;
    }

    public long getRemainingStockExcludingOrder(Long itemId, Long orderIdToExclude) {
        long topUp = inventoryRepository.sumQtyByItemIdAndType(itemId, InventoryType.T);
        long withdrawal = inventoryRepository.sumQtyByItemIdAndType(itemId, InventoryType.W);
        long ordered = orderRepository.sumQtyByItemIdExcludingId(itemId, orderIdToExclude);
        return topUp - withdrawal - ordered;
    }
}
