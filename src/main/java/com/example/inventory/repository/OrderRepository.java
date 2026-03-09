package com.example.inventory.repository;

import com.example.inventory.model.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    Optional<OrderEntity> findByOrderNo(String orderNo);

    @Query("select coalesce(sum(o.qty), 0) from OrderEntity o where o.item.id = :itemId")
    long sumQtyByItemId(@Param("itemId") Long itemId);

    @Query("select coalesce(sum(o.qty), 0) from OrderEntity o where o.item.id = :itemId and o.id <> :excludeId")
    long sumQtyByItemIdExcludingId(@Param("itemId") Long itemId, @Param("excludeId") Long excludeId);
}
