package com.project01.contract.identity.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Phát lên topic {@link com.project01.contract.identity.IdentityTopics#OTP_REQUESTED} khi đăng ký hoặc yêu cầu gửi lại OTP.
 * notification-service gửi email chứa mã OTP và link xác thực.
 * (Tên cũ: VerifyAccountRequest)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpRequestedEvent {
    private String userId;
    private String email;
    /** Mã OTP 6 số, hiệu lực 10 phút */
    private String otp;
    /** Địa chỉ FE, dùng để dựng link xác thực: {frontendUrl}/verify?userId=...&token=... */
    private String frontendUrl;
}
