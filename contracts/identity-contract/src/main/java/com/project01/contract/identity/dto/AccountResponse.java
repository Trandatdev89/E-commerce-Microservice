package com.project01.contract.identity.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Thông tin tài khoản trả về từ GET /identity/account/{id}. (Tên cũ: AccountDTO)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {
    private String id;
    private String username;
    private String email;
    private String phone;
    private String status;
    private Boolean emailVerified;
    private LocalDateTime lastLoginAt;
    @Builder.Default
    private List<String> roles = new ArrayList<>();
    private String deviceLogin;
    private String addressLogin;
}
