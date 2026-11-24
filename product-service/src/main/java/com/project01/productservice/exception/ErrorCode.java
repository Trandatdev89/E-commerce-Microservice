package com.project01.productservice.exception;


import com.project01.common.core.exception.BaseErrorCode;
import org.springframework.http.HttpStatus;

/**
 * Mã lỗi nghiệp vụ của product-service, dạng PRD_ER_xxx. Lỗi chung (400, 401, 403, 500...)
 * dùng CommonErrorCode trong common-core.
 */
public enum ErrorCode implements BaseErrorCode {
    PRODUCT_NOT_MATCH("PRD_ER_005", "Sản phẩm không phù hợp", HttpStatus.BAD_REQUEST),
    CATEGORY_NOTFOUND("PRD_ER_006", "Không tìm thấy danh mục", HttpStatus.NOT_FOUND),
    PRODUCT_NOTFOUND("PRD_ER_008", "Không tìm thấy sản phẩm", HttpStatus.NOT_FOUND),
    PRODUCT_NOT_AVAILABLE("PRD_ER_009", "Sản phẩm đã ngừng bán", HttpStatus.BAD_REQUEST),
    BRAND_NOTFOUND("PRD_ER_010", "Không tìm thấy thương hiệu", HttpStatus.NOT_FOUND),
    SKU_NOTFOUND("PRD_ER_011", "Không tìm thấy biến thể sản phẩm", HttpStatus.NOT_FOUND),
    SKU_CODE_EXISTED("PRD_ER_012", "Mã SKU đã tồn tại", HttpStatus.CONFLICT),
    ATTRIBUTE_VALUE_NOTFOUND("PRD_ER_013", "Giá trị thuộc tính không tồn tại", HttpStatus.NOT_FOUND),
    CATEGORY_PARENT_INVALID("PRD_ER_015", "Danh mục cha không hợp lệ (không được là chính nó hoặc danh mục con của nó)", HttpStatus.BAD_REQUEST),
    CATEGORY_INACTIVE("PRD_ER_016", "Danh mục đang bị ẩn, không thể gán sản phẩm", HttpStatus.BAD_REQUEST),
    BRAND_INACTIVE("PRD_ER_017", "Thương hiệu đang bị ẩn, không thể gán sản phẩm", HttpStatus.BAD_REQUEST),
    ATTRIBUTE_NOTFOUND("PRD_ER_018", "Không tìm thấy thuộc tính", HttpStatus.NOT_FOUND),
    ATTRIBUTE_CODE_EXISTED("PRD_ER_019", "Mã thuộc tính đã tồn tại", HttpStatus.CONFLICT),
    ATTRIBUTE_VALUE_EXISTED("PRD_ER_020", "Giá trị này đã có trong thuộc tính", HttpStatus.CONFLICT),
    SKU_ATTRIBUTE_DUPLICATED("PRD_ER_021", "Mỗi thuộc tính chỉ được chọn 1 giá trị cho 1 SKU (vd không chọn 2 màu)", HttpStatus.BAD_REQUEST),
    SKU_VARIANT_EXISTED("PRD_ER_022", "Sản phẩm đã có SKU với tổ hợp thuộc tính này", HttpStatus.CONFLICT),
    PRODUCT_NO_ACTIVE_SKU("PRD_ER_023", "Sản phẩm phải có ít nhất 1 SKU đang bán trước khi chuyển sang ACTIVE", HttpStatus.BAD_REQUEST),
    PRICE_INVALID("PRD_ER_024", "Giá gốc (compareAtPrice) phải lớn hơn hoặc bằng giá bán", HttpStatus.BAD_REQUEST),
    IMAGE_NOTFOUND("PRD_ER_025", "Không tìm thấy ảnh sản phẩm", HttpStatus.NOT_FOUND),
    PRICE_RANGE_INVALID("PRD_ER_026", "Khoảng giá không hợp lệ (minPrice phải nhỏ hơn hoặc bằng maxPrice)", HttpStatus.BAD_REQUEST);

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
