package com.project01.contract.inventory;

/** Trạng thái giữ hàng, trùng CHECK của inv_reservation.status */
public enum ReservationStatus {
    /** Đang giữ: đã cộng vào inv_stock.reserved, chưa trừ on_hand */
    RESERVED,
    /** Đã thanh toán: trừ on_hand + reserved, ghi phiếu xuất OUT */
    CONFIRMED,
    /** Đã nhả (hủy đơn / thanh toán lỗi / quá hạn): trả lại reserved - bước bù trừ của Saga */
    RELEASED
}
