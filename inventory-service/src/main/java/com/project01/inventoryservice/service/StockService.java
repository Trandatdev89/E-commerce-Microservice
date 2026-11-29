package com.project01.inventoryservice.service;

import com.project01.common.core.dto.response.PageResponse;
import com.project01.common.core.exception.BusinessException;
import com.project01.contract.inventory.dto.StockAvailabilityResponse;
import com.project01.contract.product.client.ProductClient;
import com.project01.contract.product.dto.SkuResponse;
import com.project01.inventoryservice.dto.request.AdjustStockRequest;
import com.project01.inventoryservice.dto.request.ReceiveStockRequest;
import com.project01.inventoryservice.dto.response.SkuStockResponse;
import com.project01.inventoryservice.dto.response.StockMovementResponse;
import com.project01.inventoryservice.dto.response.StockResponse;
import com.project01.inventoryservice.entity.Stock;
import com.project01.inventoryservice.entity.StockMovement;
import com.project01.inventoryservice.entity.Warehouse;
import com.project01.inventoryservice.enums.MovementType;
import com.project01.inventoryservice.exception.ErrorCode;
import com.project01.inventoryservice.mapper.InventoryMapper;
import com.project01.inventoryservice.repository.StockMovementRepository;
import com.project01.inventoryservice.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** Tra cứu tồn kho, nhập kho, kiểm kê (trang quản trị) và tra cứu còn hàng (public) */
@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository movementRepository;
    private final WarehouseService warehouseService;
    private final ProductClient productClient;
    private final InventoryMapper mapper;

    @Value("${inventory.low-stock-threshold:5}")
    private int lowStockThreshold;

    // ---------------------------------------------------------------- tra cứu

    /** Số lượng còn bán được của từng SKU (cộng các kho đang hoạt động). SKU chưa từng nhập kho -> 0 */
    @Transactional(readOnly = true)
    public List<StockAvailabilityResponse> getAvailability(List<Long> skuIds) {
        LinkedHashSet<Long> ids = new LinkedHashSet<>(skuIds);
        Map<Long, Integer> available = new HashMap<>();
        for (Object[] row : stockRepository.sumAvailableBySkuIds(ids)) {
            available.put((Long) row[0], ((Number) row[1]).intValue());
        }
        return ids.stream().map(id -> {
            int qty = Math.max(0, available.getOrDefault(id, 0));
            return StockAvailabilityResponse.builder().skuId(id).available(qty).inStock(qty > 0).build();
        }).toList();
    }

    @Transactional(readOnly = true)
    public SkuStockResponse getBySku(Long skuId) {
        List<StockResponse> rows = mapper.toStockResponses(stockRepository.findAllBySkuIdOrderByWarehouseIdAsc(skuId));
        return SkuStockResponse.builder()
                .skuId(skuId)
                .totalOnHand(rows.stream().mapToInt(StockResponse::getOnHand).sum())
                .totalReserved(rows.stream().mapToInt(StockResponse::getReserved).sum())
                .totalAvailable(rows.stream().mapToInt(StockResponse::getAvailable).sum())
                .warehouses(rows)
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<StockResponse> search(Long skuId, Long warehouseId, boolean lowStockOnly, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("skuId").and(Sort.by("warehouseId")));
        return PageResponse.of(stockRepository.search(skuId, warehouseId, lowStockOnly ? lowStockThreshold : null, pageable),
                mapper::toStockResponses);
    }

    @Transactional(readOnly = true)
    public PageResponse<StockMovementResponse> getMovements(Long skuId, Long warehouseId, String refCode, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        return PageResponse.of(movementRepository.search(skuId, warehouseId, refCode, pageable), mapper::toMovementResponses);
    }

    // ---------------------------------------------------------------- nhập kho / kiểm kê

    /** Nhập kho (IN) hoặc nhận hàng khách trả (RETURN): cộng on_hand, ghi lịch sử */
    @Transactional
    public StockResponse receive(ReceiveStockRequest request) {
        Warehouse warehouse = warehouseService.getActive(request.getWarehouseId());
        Stock stock = lockOrCreate(request.getSkuId(), warehouse.getId());
        stock.setOnHand(stock.getOnHand() + request.getQuantity());
        stock = stockRepository.save(stock);

        MovementType type = Boolean.TRUE.equals(request.getCustomerReturn()) ? MovementType.RETURN : MovementType.IN;
        recordMovement(stock, type, request.getQuantity(), request.getRefCode(), request.getNote());
        return mapper.toStockResponse(stock, warehouse);
    }

    /**
     * Kiểm kê: đặt on_hand = số đếm thực tế, ghi phần chênh lệch là ADJUST_IN / ADJUST_OUT.
     * Không cho thấp hơn số đang giữ cho đơn (reserved), vì các đơn đó đã được hứa giao hàng.
     */
    @Transactional
    public StockResponse adjust(AdjustStockRequest request) {
        Warehouse warehouse = warehouseService.get(request.getWarehouseId());
        Stock stock = lockOrCreate(request.getSkuId(), warehouse.getId());
        if (request.getActualOnHand() < stock.getReserved()) {
            throw new BusinessException(ErrorCode.ADJUST_BELOW_RESERVED);
        }
        int diff = request.getActualOnHand() - stock.getOnHand();
        if (diff == 0) {
            return mapper.toStockResponse(stock, warehouse);
        }
        stock.setOnHand(request.getActualOnHand());
        stock = stockRepository.save(stock);
        recordMovement(stock, diff > 0 ? MovementType.ADJUST_IN : MovementType.ADJUST_OUT, Math.abs(diff), null, request.getNote());
        return mapper.toStockResponse(stock, warehouse);
    }

    /** Khóa dòng tồn kho; nếu SKU chưa từng có ở kho này thì kiểm tra SKU tồn tại bên product-service rồi tạo mới */
    private Stock lockOrCreate(Long skuId, Long warehouseId) {
        return stockRepository.lockBySkuIdAndWarehouseId(skuId, warehouseId).orElseGet(() -> {
            ensureSkuExists(skuId);
            return Stock.builder().skuId(skuId).warehouseId(warehouseId).onHand(0).reserved(0).build();
        });
    }

    /** sku_id không có FK sang prd_sku (khác service) nên phải hỏi product-service */
    private void ensureSkuExists(Long skuId) {
        List<SkuResponse> skus = productClient.getSkusByIds(List.of(skuId)).getData();
        if (skus == null || skus.isEmpty()) {
            throw new BusinessException("SKU #" + skuId + " không tồn tại bên product-service", ErrorCode.STOCK_NOTFOUND);
        }
    }

    void recordMovement(Stock stock, MovementType type, int quantity, String refCode, String note) {
        movementRepository.save(StockMovement.builder()
                .skuId(stock.getSkuId())
                .warehouseId(stock.getWarehouseId())
                .type(type)
                .quantity(quantity)
                .onHandAfter(stock.getOnHand())
                .refCode(refCode)
                .note(note)
                .build());
    }
}
