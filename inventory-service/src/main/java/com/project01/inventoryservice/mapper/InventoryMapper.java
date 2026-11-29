package com.project01.inventoryservice.mapper;

import com.project01.contract.inventory.ReservationStatus;
import com.project01.contract.inventory.dto.ReservationLineResponse;
import com.project01.contract.inventory.dto.ReservationResponse;
import com.project01.inventoryservice.dto.response.StockMovementResponse;
import com.project01.inventoryservice.dto.response.StockResponse;
import com.project01.inventoryservice.dto.response.WarehouseResponse;
import com.project01.inventoryservice.entity.Reservation;
import com.project01.inventoryservice.entity.Stock;
import com.project01.inventoryservice.entity.StockMovement;
import com.project01.inventoryservice.entity.Warehouse;
import com.project01.inventoryservice.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InventoryMapper {

    private final WarehouseRepository warehouseRepository;

    @Value("${inventory.low-stock-threshold:5}")
    private int lowStockThreshold;

    public WarehouseResponse toWarehouseResponse(Warehouse w) {
        return WarehouseResponse.builder()
                .id(w.getId())
                .code(w.getCode())
                .name(w.getName())
                .provinceCode(w.getProvinceCode())
                .wardCode(w.getWardCode())
                .addressDetail(w.getAddressDetail())
                .isActive(w.getIsActive())
                .build();
    }

    /** Map nhiều dòng tồn kho, tra tên kho 1 lần cho cả danh sách */
    public List<StockResponse> toStockResponses(List<Stock> stocks) {
        Map<Long, Warehouse> warehouses = warehouseById(stocks.stream().map(Stock::getWarehouseId).toList());
        return stocks.stream().map(s -> toStockResponse(s, warehouses.get(s.getWarehouseId()))).toList();
    }

    public StockResponse toStockResponse(Stock s, Warehouse w) {
        return StockResponse.builder()
                .id(s.getId())
                .skuId(s.getSkuId())
                .warehouseId(s.getWarehouseId())
                .warehouseCode(w == null ? null : w.getCode())
                .warehouseName(w == null ? null : w.getName())
                .onHand(s.getOnHand())
                .reserved(s.getReserved())
                .available(s.getAvailable())
                .lowStock(s.getAvailable() <= lowStockThreshold)
                .updatedAt(s.getUpdatedAt())
                .updatedBy(s.getUpdatedBy())
                .build();
    }

    public List<StockMovementResponse> toMovementResponses(List<StockMovement> movements) {
        Map<Long, Warehouse> warehouses = warehouseById(movements.stream().map(StockMovement::getWarehouseId).toList());
        return movements.stream().map(m -> {
            Warehouse w = warehouses.get(m.getWarehouseId());
            return StockMovementResponse.builder()
                    .id(m.getId())
                    .skuId(m.getSkuId())
                    .warehouseId(m.getWarehouseId())
                    .warehouseCode(w == null ? null : w.getCode())
                    .type(m.getType())
                    .quantity(m.getQuantity())
                    .change(m.getType().getSign() * m.getQuantity())
                    .onHandAfter(m.getOnHandAfter())
                    .refCode(m.getRefCode())
                    .note(m.getNote())
                    .createdAt(m.getCreatedAt())
                    .createdBy(m.getCreatedBy())
                    .build();
        }).toList();
    }

    /**
     * Gộp các dòng giữ hàng của 1 đơn thành 1 kết quả.
     * Trạng thái chung: còn dòng RESERVED -> RESERVED; tất cả CONFIRMED -> CONFIRMED; còn lại RELEASED.
     */
    public ReservationResponse toReservationResponse(String orderCode, List<Reservation> rows) {
        Map<Long, Warehouse> warehouses = warehouseById(rows.stream().map(Reservation::getWarehouseId).toList());
        ReservationStatus status;
        if (rows.stream().anyMatch(r -> r.getStatus() == ReservationStatus.RESERVED)) {
            status = ReservationStatus.RESERVED;
        } else if (!rows.isEmpty() && rows.stream().allMatch(r -> r.getStatus() == ReservationStatus.CONFIRMED)) {
            status = ReservationStatus.CONFIRMED;
        } else {
            status = ReservationStatus.RELEASED;
        }
        LocalDateTime expiresAt = rows.stream().map(Reservation::getExpiresAt).filter(Objects::nonNull)
                .min(Comparator.naturalOrder()).orElse(null);
        return ReservationResponse.builder()
                .orderCode(orderCode)
                .status(status)
                .expiresAt(expiresAt)
                .lines(rows.stream().map(r -> ReservationLineResponse.builder()
                        .skuId(r.getSkuId())
                        .warehouseId(r.getWarehouseId())
                        .warehouseCode(warehouses.containsKey(r.getWarehouseId()) ? warehouses.get(r.getWarehouseId()).getCode() : null)
                        .quantity(r.getQuantity())
                        .build()).toList())
                .build();
    }

    private Map<Long, Warehouse> warehouseById(List<Long> ids) {
        return warehouseRepository.findAllById(ids.stream().distinct().toList()).stream()
                .collect(Collectors.toMap(Warehouse::getId, Function.identity()));
    }
}
