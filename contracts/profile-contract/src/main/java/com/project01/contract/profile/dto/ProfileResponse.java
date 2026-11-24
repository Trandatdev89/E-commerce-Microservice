package com.project01.contract.profile.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Hồ sơ người dùng trả về từ profile-service. (Tên cũ: ProfileDTO)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponse {
    private String id;
    /** id tài khoản bên identity-service (giữ tên "userid" cho khớp document Mongo và FE) */
    private String userid;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
}
