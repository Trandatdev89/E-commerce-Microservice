package com.project01.contract.payment;

/**
 * Phương thức thanh toán, trùng với bảng pay_method.code. payment-service sở hữu danh sách này.
 */
public enum PaymentMethod {
    COD,
    VNPAY,
    MOMO,
    BANK_TRANSFER
}
