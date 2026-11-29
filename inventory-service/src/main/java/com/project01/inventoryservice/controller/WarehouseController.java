package com.project01.inventoryservice.controller;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.inventoryservice.dto.request.WarehouseRequest;
import com.project01.inventoryservice.dto.response.WarehouseResponse;
import com.project01.inventoryservice.service.WarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Quản lý kho: xem cho ADMIN + SELLER, thêm / sửa / ngừng hoạt động chỉ ADMIN */
@RestController
@RequiredArgsConstructor
@RequestMapping("/private/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SELLER')")
    @Operation(summary = "Danh sách kho", description = "Gồm cả kho ngừng hoạt động")
    public ResponseData<List<WarehouseResponse>> getAll() {
        return new ResponseData<List<WarehouseResponse>>().success(warehouseService.getAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Thêm kho")
    public ResponseData<WarehouseResponse> create(@Valid @RequestBody WarehouseRequest request) {
        return new ResponseData<WarehouseResponse>().success(warehouseService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Sửa kho", description = "Không đổi được mã kho")
    public ResponseData<WarehouseResponse> update(@PathVariable(name = "id") Long id, @Valid @RequestBody WarehouseRequest request) {
        return new ResponseData<WarehouseResponse>().success(warehouseService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ngừng hoạt động kho", description = "Không xóa; kho ngừng hoạt động không được dùng để giữ hàng")
    public ResponseData<Void> deactivate(@PathVariable(name = "id") Long id) {
        warehouseService.deactivate(id);
        return new ResponseData<Void>().success();
    }
}
