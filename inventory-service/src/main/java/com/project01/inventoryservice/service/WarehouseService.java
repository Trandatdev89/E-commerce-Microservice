package com.project01.inventoryservice.service;

import com.project01.common.core.exception.BusinessException;
import com.project01.inventoryservice.dto.request.WarehouseRequest;
import com.project01.inventoryservice.dto.response.WarehouseResponse;
import com.project01.inventoryservice.entity.Warehouse;
import com.project01.inventoryservice.exception.ErrorCode;
import com.project01.inventoryservice.mapper.InventoryMapper;
import com.project01.inventoryservice.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final InventoryMapper mapper;

    public List<WarehouseResponse> getAll() {
        return warehouseRepository.findAllByOrderByIdAsc().stream().map(mapper::toWarehouseResponse).toList();
    }

    @Transactional
    public WarehouseResponse create(WarehouseRequest request) {
        if (warehouseRepository.existsByCode(request.getCode())) {
            throw new BusinessException(ErrorCode.WAREHOUSE_CODE_EXISTED);
        }
        Warehouse warehouse = Warehouse.builder()
                .code(request.getCode())
                .name(request.getName().trim())
                .provinceCode(request.getProvinceCode())
                .wardCode(request.getWardCode())
                .addressDetail(request.getAddressDetail())
                .isActive(request.getIsActive() == null || request.getIsActive())
                .build();
        return mapper.toWarehouseResponse(warehouseRepository.save(warehouse));
    }

    /** Không cho đổi mã kho: mã đã nằm trong lịch sử nhập / xuất và giữ hàng */
    @Transactional
    public WarehouseResponse update(Long id, WarehouseRequest request) {
        Warehouse warehouse = get(id);
        warehouse.setName(request.getName().trim());
        warehouse.setProvinceCode(request.getProvinceCode());
        warehouse.setWardCode(request.getWardCode());
        warehouse.setAddressDetail(request.getAddressDetail());
        if (request.getIsActive() != null) {
            warehouse.setIsActive(request.getIsActive());
        }
        return mapper.toWarehouseResponse(warehouseRepository.save(warehouse));
    }

    /** Ngừng hoạt động: không xóa vì tồn kho / lịch sử còn tham chiếu. Kho ngừng hoạt động không được dùng để giữ hàng */
    @Transactional
    public void deactivate(Long id) {
        Warehouse warehouse = get(id);
        warehouse.setIsActive(false);
        warehouseRepository.save(warehouse);
    }

    public Warehouse get(Long id) {
        return warehouseRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.WAREHOUSE_NOTFOUND));
    }

    public Warehouse getActive(Long id) {
        Warehouse warehouse = get(id);
        if (!Boolean.TRUE.equals(warehouse.getIsActive())) {
            throw new BusinessException(ErrorCode.WAREHOUSE_INACTIVE);
        }
        return warehouse;
    }
}
