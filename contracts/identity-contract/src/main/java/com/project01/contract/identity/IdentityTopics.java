package com.project01.contract.identity;

/**
 * Tên các topic Kafka do identity-service phát. Bên gửi và bên nhận cùng dùng hằng số này để không gõ sai.
 */
public final class IdentityTopics {

    /** {@link com.project01.contract.identity.event.OtpRequestedEvent} - notification-service gửi email OTP */
    public static final String OTP_REQUESTED = "identity-topic";

    /** {@link com.project01.contract.identity.event.AccountVerifiedEvent} - profile-service tạo hồ sơ */
    public static final String ACCOUNT_VERIFIED = "account-verified-topic";

    /** {@link com.project01.contract.identity.event.NewDeviceLoginEvent} - notification-service gửi cảnh báo */
    public static final String NEW_DEVICE_LOGIN = "new-device-login-topic";

    private IdentityTopics() {
    }
}
