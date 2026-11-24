package com.project01.productservice.service;

import com.project01.productservice.dto.request.AttributeRequest;
import com.project01.productservice.dto.request.AttributeValueRequest;
import com.project01.productservice.dto.response.AttributeResponse;
import com.project01.productservice.dto.response.AttributeValueResponse;

import java.util.List;

public interface AttributeService {
    /** Thuộc tính kèm danh sách giá trị. activeOnly = true cho bộ lọc phía khách */
    List<AttributeResponse> getAll(boolean activeOnly);

    AttributeResponse create(AttributeRequest request);

    AttributeResponse update(Long id, AttributeRequest request);

    AttributeValueResponse addValue(Long attributeId, AttributeValueRequest request);

    AttributeValueResponse updateValue(Long valueId, AttributeValueRequest request);

    /** Ẩn giá trị (SKU cũ vẫn tham chiếu nên không xóa cứng) */
    void deactivateValue(Long valueId);
}
