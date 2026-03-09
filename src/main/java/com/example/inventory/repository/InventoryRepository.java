package com.example.inventory.repository;

import com.example.inventory.model.Inventory;
import com.example.inventory.model.InventoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @Query("select coalesce(sum(i.qty), 0) from Inventory i where i.item.id = :itemId and i.type = :type")
    long sumQtyByItemIdAndType(@Param("itemId") Long itemId, @Param("type") InventoryType type);

    @Query("select coalesce(sum(i.qty), 0) from Inventory i where i.item.id = :itemId and i.type = :type and i.id <> :excludeId")
    long sumQtyByItemIdAndTypeExcludingId(@Param("itemId") Long itemId, @Param("type") InventoryType type, @Param("excludeId") Long excludeId);
}
