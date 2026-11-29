package com.project01.inventoryservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseRequest {
    @NotBlank(message = "Mã kho không được để trống")
    @Pattern(regexp = "^[A-Z0-9_]{2,50}$", message = "Mã kho viết HOA, không dấu, vd HN01, HCM01")
    private String code;

    @NotBlank(message = "Tên kho không được để trống")
    @Size(max = 150, message = "Tên kho tối đa 150 ký tự")
    private String name;

    @Size(max = 10, message = "Mã tỉnh tối đa 10 ký tự")
    private String provinceCode;

    @Size(max = 10, message = "Mã phường / xã tối đa 10 ký tự")
    private String wardCode;

    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
    private String addressDetail;

    private Boolean isActive;
}
