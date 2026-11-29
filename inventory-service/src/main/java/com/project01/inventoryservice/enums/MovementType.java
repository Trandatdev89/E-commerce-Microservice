package com.project01.inventoryservice.enums;

/** Loại phát sinh kho, trùng CHECK của inv_stock_movement.type. quantity luôn dương, chiều tăng / giảm theo loại */
public enum MovementType {
    /** Nhập kho (+) */
    IN(1),
    /** Xuất bán khi đơn thanh toán xong (-) */
    OUT(-1),
    /** Khách trả hàng (+) */
    RETURN(1),
    /** Kiểm kê thấy thừa (+) */
    ADJUST_IN(1),
    /** Kiểm kê thấy thiếu / hỏng (-) */
    ADJUST_OUT(-1);

    private final int sign;

    MovementType(int sign) {
        this.sign = sign;
    }

    public int getSign() {
        return sign;
    }
}
