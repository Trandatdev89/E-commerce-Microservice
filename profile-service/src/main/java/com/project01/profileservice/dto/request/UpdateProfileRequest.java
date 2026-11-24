package com.project01.profileservice.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cập nhật hồ sơ (PATCH): field nào null thì giữ nguyên giá trị cũ.
 * Không cho sửa id / userid - lấy từ đường dẫn.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    @Size(max = 100, message = "Họ tối đa 100 ký tự")
    private String firstName;

    @Size(max = 100, message = "Tên tối đa 100 ký tự")
    private String lastName;

    @Email(message = "Email không đúng định dạng")
    private String email;

    @Pattern(regexp = "^(\\+84|0)\\d{9,10}$", message = "Số điện thoại không hợp lệ")
    private String phone;

    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
    private String address;
}
