package com.project01.inventoryservice.repository;

import com.project01.inventoryservice.entity.Stock;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Long> {

    /**
     * Khóa các dòng tồn kho (SELECT ... FOR UPDATE) trước khi giữ / trừ hàng: 2 đơn mua cùng SKU cùng lúc
     * sẽ xếp hàng chờ nhau thay vì cùng đọc thấy "còn 1" rồi cùng bán (overselling).
     * Sắp xếp cố định theo (skuId, warehouseId) để các giao dịch luôn khóa theo cùng thứ tự -> tránh deadlock.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Stock s WHERE s.skuId IN :skuIds ORDER BY s.skuId, s.warehouseId")
    List<Stock> lockBySkuIds(@Param("skuIds") Collection<Long> skuIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Stock s WHERE s.skuId = :skuId AND s.warehouseId = :warehouseId")
    Optional<Stock> lockBySkuIdAndWarehouseId(@Param("skuId") Long skuId, @Param("warehouseId") Long warehouseId);

    List<Stock> findAllBySkuIdOrderByWarehouseIdAsc(Long skuId);

    /** Tồn có thể bán của các SKU, chỉ tính kho đang hoạt động */
    @Query("SELECT s.skuId, SUM(s.onHand - s.reserved) FROM Stock s, Warehouse w "
            + "WHERE w.id = s.warehouseId AND w.isActive = true AND s.skuId IN :skuIds GROUP BY s.skuId")
    List<Object[]> sumAvailableBySkuIds(@Param("skuIds") Collection<Long> skuIds);

    @Query("SELECT s FROM Stock s WHERE (:skuId IS NULL OR s.skuId = :skuId) "
            + "AND (:warehouseId IS NULL OR s.warehouseId = :warehouseId) "
            + "AND (:maxAvailable IS NULL OR s.onHand - s.reserved <= :maxAvailable)")
    Page<Stock> search(@Param("skuId") Long skuId, @Param("warehouseId") Long warehouseId,
                       @Param("maxAvailable") Integer maxAvailable, Pageable pageable);
}
