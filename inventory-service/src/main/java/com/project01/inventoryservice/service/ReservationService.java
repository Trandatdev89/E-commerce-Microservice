package com.project01.inventoryservice.service;

import com.project01.common.core.exception.BusinessException;
import com.project01.contract.inventory.ReservationStatus;
import com.project01.contract.inventory.dto.ReservationItemRequest;
import com.project01.contract.inventory.dto.ReservationResponse;
import com.project01.contract.inventory.dto.ReserveStockRequest;
import com.project01.inventoryservice.entity.Reservation;
import com.project01.inventoryservice.entity.Stock;
import com.project01.inventoryservice.entity.Warehouse;
import com.project01.inventoryservice.enums.MovementType;
import com.project01.inventoryservice.exception.ErrorCode;
import com.project01.inventoryservice.mapper.InventoryMapper;
import com.project01.inventoryservice.repository.ReservationRepository;
import com.project01.inventoryservice.repository.StockRepository;
import com.project01.inventoryservice.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Giữ hàng cho đơn - phần của inventory trong Saga đặt hàng:
 * <pre>
 *   tạo đơn      -> reserve : reserved += q            (RESERVED, có hạn)
 *   thanh toán OK -> confirm : on_hand -= q, reserved -= q, ghi phiếu OUT (CONFIRMED)
 *   hủy / lỗi / quá hạn -> release : reserved -= q     (RELEASED, bước bù trừ)
 * </pre>
 * Cả 3 thao tác đều idempotent theo orderCode: Saga / Kafka giao lại message cũng không trừ kho 2 lần.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final StockRepository stockRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockService stockService;
    private final InventoryMapper mapper;

    @Value("${inventory.reservation.ttl-minutes:15}")
    private long ttlMinutes;

    @Transactional(readOnly = true)
    public ReservationResponse get(String orderCode) {
        List<Reservation> rows = reservationRepository.findAllByOrderCodeOrderByIdAsc(orderCode);
        if (rows.isEmpty()) {
            throw new BusinessException(ErrorCode.RESERVATION_NOTFOUND);
        }
        return mapper.toReservationResponse(orderCode, rows);
    }

    /** Giữ hàng cho cả đơn: đủ hết thì giữ, thiếu 1 dòng là không giữ dòng nào (all-or-nothing) */
    @Transactional
    public ReservationResponse reserve(ReserveStockRequest request) {
        String orderCode = request.getOrderCode();
        List<Reservation> existing = reservationRepository.findAllByOrderCodeOrderByIdAsc(orderCode);
        if (!existing.isEmpty()) {
            // Gọi lại (retry / message giao lại): trả kết quả cũ, không giữ thêm
            return mapper.toReservationResponse(orderCode, existing);
        }

        Map<Long, Integer> wanted = new LinkedHashMap<>();
        for (ReservationItemRequest item : request.getItems()) {
            if (wanted.put(item.getSkuId(), item.getQuantity()) != null) {
                throw new BusinessException(ErrorCode.DUPLICATE_SKU);
            }
        }

        Set<Long> activeWarehouses = warehouseRepository.findAllByIsActiveTrue().stream()
                .map(Warehouse::getId).collect(Collectors.toSet());
        Map<Long, List<Stock>> stocksBySku = stockRepository.lockBySkuIds(wanted.keySet()).stream()
                .filter(s -> activeWarehouses.contains(s.getWarehouseId()))
                .collect(Collectors.groupingBy(Stock::getSkuId));

        // 1. Tính phương án lấy hàng cho từng SKU, chưa sửa gì
        Map<Stock, Integer> plan = new LinkedHashMap<>();
        List<String> shortages = new ArrayList<>();
        wanted.forEach((skuId, qty) -> {
            List<Stock> candidates = stocksBySku.getOrDefault(skuId, List.of());
            Map<Stock, Integer> allocation = allocate(candidates, qty);
            if (allocation == null) {
                int available = candidates.stream().mapToInt(Stock::getAvailable).sum();
                shortages.add("SKU #" + skuId + " (cần " + qty + ", còn " + Math.max(0, available) + ")");
            } else {
                plan.putAll(allocation);
            }
        });
        if (!shortages.isEmpty()) {
            throw new BusinessException("Không đủ hàng: " + String.join(", ", shortages), ErrorCode.OUT_OF_STOCK);
        }

        // 2. Đủ hết mới ghi: cộng reserved + tạo dòng giữ hàng
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(ttlMinutes);
        List<Reservation> rows = new ArrayList<>();
        plan.forEach((stock, qty) -> {
            stock.setReserved(stock.getReserved() + qty);
            rows.add(Reservation.builder()
                    .orderCode(orderCode)
                    .skuId(stock.getSkuId())
                    .warehouseId(stock.getWarehouseId())
                    .quantity(qty)
                    .status(ReservationStatus.RESERVED)
                    .expiresAt(expiresAt)
                    .build());
        });
        stockRepository.saveAll(plan.keySet());
        List<Reservation> saved = reservationRepository.saveAll(rows);
        log.info("Reserved stock for order {}: {} line(s), expires at {}", orderCode, saved.size(), expiresAt);
        return mapper.toReservationResponse(orderCode, saved);
    }

    /**
     * Chọn kho lấy hàng: ưu tiên 1 kho đủ hàng (giao 1 lần, ít phí ship); không có thì gom từ các kho
     * còn nhiều hàng nhất. Trả null nếu tổng các kho vẫn không đủ.
     */
    private Map<Stock, Integer> allocate(List<Stock> candidates, int qty) {
        List<Stock> sorted = candidates.stream()
                .filter(s -> s.getAvailable() > 0)
                .sorted(Comparator.comparingInt(Stock::getAvailable).reversed().thenComparing(Stock::getWarehouseId))
                .toList();
        Optional<Stock> single = sorted.stream().filter(s -> s.getAvailable() >= qty)
                .min(Comparator.comparingInt(Stock::getAvailable));
        if (single.isPresent()) {
            return Map.of(single.get(), qty);
        }
        Map<Stock, Integer> result = new LinkedHashMap<>();
        int remaining = qty;
        for (Stock s : sorted) {
            int take = Math.min(remaining, s.getAvailable());
            result.put(s, take);
            remaining -= take;
            if (remaining == 0) {
                return result;
            }
        }
        return null;
    }

    /** Thanh toán thành công: trừ hẳn khỏi kho, ghi phiếu xuất OUT */
    @Transactional
    public ReservationResponse confirm(String orderCode) {
        List<Reservation> rows = reservationRepository.findAllByOrderCodeOrderByIdAsc(orderCode);
        if (rows.isEmpty()) {
            throw new BusinessException(ErrorCode.RESERVATION_NOTFOUND);
        }
        if (rows.stream().anyMatch(r -> r.getStatus() == ReservationStatus.RELEASED)) {
            throw new BusinessException(ErrorCode.RESERVATION_ALREADY_RELEASED);
        }
        List<Reservation> pending = rows.stream().filter(r -> r.getStatus() == ReservationStatus.RESERVED).toList();
        if (pending.isEmpty()) {
            return mapper.toReservationResponse(orderCode, rows); // đã xác nhận trước đó
        }
        Map<String, Stock> stocks = lockStocks(pending);
        for (Reservation r : pending) {
            Stock stock = stocks.get(key(r.getSkuId(), r.getWarehouseId()));
            stock.setOnHand(stock.getOnHand() - r.getQuantity());
            stock.setReserved(stock.getReserved() - r.getQuantity());
            r.setStatus(ReservationStatus.CONFIRMED);
        }
        stockRepository.saveAll(stocks.values());
        reservationRepository.saveAll(pending);
        for (Reservation r : pending) {
            stockService.recordMovement(stocks.get(key(r.getSkuId(), r.getWarehouseId())), MovementType.OUT,
                    r.getQuantity(), orderCode, "Xuất bán theo đơn " + orderCode);
        }
        log.info("Confirmed stock for order {}", orderCode);
        return mapper.toReservationResponse(orderCode, rows);
    }

    /**
     * Nhả hàng (bù trừ Saga): trả lại phần đang giữ. Đơn chưa từng giữ hàng thì không làm gì -
     * bước bù trừ phải chạy an toàn kể cả khi bước giữ hàng trước đó thất bại.
     */
    @Transactional
    public ReservationResponse release(String orderCode) {
        List<Reservation> rows = reservationRepository.findAllByOrderCodeOrderByIdAsc(orderCode);
        if (rows.stream().anyMatch(r -> r.getStatus() == ReservationStatus.CONFIRMED)) {
            // Đã xuất kho thì phải đi luồng trả hàng (RETURN), không nhả được
            throw new BusinessException(ErrorCode.RESERVATION_ALREADY_CONFIRMED);
        }
        releaseRows(rows);
        return mapper.toReservationResponse(orderCode, rows);
    }

    /** Job gọi: chỉ nhả nếu vẫn còn RESERVED và đã quá hạn (kiểm tra lại trong transaction có khóa) */
    @Transactional
    public void releaseIfExpired(String orderCode) {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> expired = reservationRepository.findAllByOrderCodeOrderByIdAsc(orderCode).stream()
                .filter(r -> r.getStatus() == ReservationStatus.RESERVED && r.getExpiresAt().isBefore(now))
                .toList();
        if (!expired.isEmpty()) {
            releaseRows(expired);
            log.info("Released expired reservation of order {}", orderCode);
        }
    }

    private void releaseRows(List<Reservation> rows) {
        List<Reservation> pending = rows.stream().filter(r -> r.getStatus() == ReservationStatus.RESERVED).toList();
        if (pending.isEmpty()) {
            return;
        }
        Map<String, Stock> stocks = lockStocks(pending);
        for (Reservation r : pending) {
            Stock stock = stocks.get(key(r.getSkuId(), r.getWarehouseId()));
            stock.setReserved(Math.max(0, stock.getReserved() - r.getQuantity()));
            r.setStatus(ReservationStatus.RELEASED);
        }
        stockRepository.saveAll(stocks.values());
        reservationRepository.saveAll(pending);
    }

    private Map<String, Stock> lockStocks(List<Reservation> rows) {
        Set<Long> skuIds = rows.stream().map(Reservation::getSkuId).collect(Collectors.toSet());
        return stockRepository.lockBySkuIds(skuIds).stream()
                .collect(Collectors.toMap(s -> key(s.getSkuId(), s.getWarehouseId()), Function.identity()));
    }

    private static String key(Long skuId, Long warehouseId) {
        return skuId + ":" + warehouseId;
    }
}
