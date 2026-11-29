package com.project01.inventoryservice.repository;

import com.project01.inventoryservice.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    @Query("SELECT m FROM StockMovement m WHERE (:skuId IS NULL OR m.skuId = :skuId) "
            + "AND (:warehouseId IS NULL OR m.warehouseId = :warehouseId) "
            + "AND (:refCode IS NULL OR m.refCode = :refCode)")
    Page<StockMovement> search(@Param("skuId") Long skuId, @Param("warehouseId") Long warehouseId,
                               @Param("refCode") String refCode, Pageable pageable);
}
