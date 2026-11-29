package com.project01.productservice.service;

import com.project01.productservice.dto.request.AttributeRequest;
import com.project01.productservice.dto.request.AttributeValueRequest;
import com.project01.productservice.dto.response.AttributeResponse;
import com.project01.productservice.dto.response.AttributeValueResponse;

import java.util.List;

public interface AttributeService {
    List<AttributeResponse> getAll(boolean activeOnly);

    AttributeResponse create(AttributeRequest request);

    AttributeResponse update(Long id, AttributeRequest request);

    AttributeValueResponse addValue(Long attributeId, AttributeValueRequest request);

    AttributeValueResponse updateValue(Long valueId, AttributeValueRequest request);

    void deactivateValue(Long valueId);
}
