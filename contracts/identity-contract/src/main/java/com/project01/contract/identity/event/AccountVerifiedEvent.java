package com.project01.contract.identity.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Phát lên topic {@link com.project01.contract.identity.IdentityTopics#ACCOUNT_VERIFIED} khi tài khoản xác thực OTP thành công.
 * profile-service nghe event này để tạo hồ sơ. Không chứa mật khẩu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountVerifiedEvent {
    private String userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String address;
}
