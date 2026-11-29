package com.project01.inventoryservice.exception;

import com.project01.common.core.exception.BaseErrorCode;
import org.springframework.http.HttpStatus;

public enum ErrorCode implements BaseErrorCode {
    WAREHOUSE_NOTFOUND("INV_ER_001", "Không tìm thấy kho", HttpStatus.NOT_FOUND),
    WAREHOUSE_CODE_EXISTED("INV_ER_002", "Mã kho đã tồn tại", HttpStatus.CONFLICT),
    WAREHOUSE_INACTIVE("INV_ER_003", "Kho đang ngừng hoạt động", HttpStatus.BAD_REQUEST),
    STOCK_NOTFOUND("INV_ER_004", "SKU chưa có tồn kho tại kho này", HttpStatus.NOT_FOUND),
    OUT_OF_STOCK("INV_ER_005", "Không đủ hàng trong kho", HttpStatus.CONFLICT),
    ADJUST_BELOW_RESERVED("INV_ER_006", "Tồn sau kiểm kê không được nhỏ hơn số lượng đang giữ cho đơn", HttpStatus.BAD_REQUEST),
    RESERVATION_NOTFOUND("INV_ER_007", "Không tìm thấy giữ hàng của đơn này", HttpStatus.NOT_FOUND),
    RESERVATION_ALREADY_RELEASED("INV_ER_008", "Giữ hàng đã bị nhả (đơn đã hủy hoặc quá hạn), không thể xác nhận", HttpStatus.CONFLICT),
    RESERVATION_ALREADY_CONFIRMED("INV_ER_009", "Đơn đã xác nhận xuất kho, không thể nhả hàng", HttpStatus.CONFLICT),
    DUPLICATE_SKU("INV_ER_010", "Mỗi SKU chỉ xuất hiện 1 lần trong yêu cầu", HttpStatus.BAD_REQUEST),
    RESERVATION_EXPIRED("INV_ER_011", "Giữ hàng đã quá hạn, vui lòng đặt lại", HttpStatus.CONFLICT);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
