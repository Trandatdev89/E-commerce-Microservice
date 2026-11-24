package com.project01.productservice.service.impl;

import com.project01.common.core.exception.BusinessException;
import com.project01.productservice.dto.request.AttributeRequest;
import com.project01.productservice.dto.request.AttributeValueRequest;
import com.project01.productservice.dto.response.AttributeResponse;
import com.project01.productservice.dto.response.AttributeValueResponse;
import com.project01.productservice.entity.Attribute;
import com.project01.productservice.entity.AttributeValue;
import com.project01.productservice.exception.ErrorCode;
import com.project01.productservice.repository.AttributeRepository;
import com.project01.productservice.repository.AttributeValueRepository;
import com.project01.productservice.service.AttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttributeServiceImpl implements AttributeService {

    private final AttributeRepository attributeRepository;
    private final AttributeValueRepository attributeValueRepository;

    @Override
    public List<AttributeResponse> getAll(boolean activeOnly) {
        List<Attribute> attributes = activeOnly
                ? attributeRepository.findAllByIsActiveTrueOrderBySortOrderAscIdAsc()
                : attributeRepository.findAllByOrderBySortOrderAscIdAsc();
        Map<Long, List<AttributeValue>> valuesByAttribute = attributeValueRepository
                .findAllByAttributeIdInOrderBySortOrderAscIdAsc(attributes.stream().map(Attribute::getId).toList())
                .stream()
                .filter(value -> !activeOnly || Boolean.TRUE.equals(value.getIsActive()))
                .collect(Collectors.groupingBy(AttributeValue::getAttributeId));
        return attributes.stream()
                .map(attribute -> toResponse(attribute, valuesByAttribute.getOrDefault(attribute.getId(), List.of())))
                .toList();
    }

    @Override
    @Transactional
    public AttributeResponse create(AttributeRequest request) {
        if (attributeRepository.existsByCode(request.getCode())) {
            throw new BusinessException(ErrorCode.ATTRIBUTE_CODE_EXISTED);
        }
        Attribute attribute = attributeRepository.save(Attribute.builder()
                .code(request.getCode())
                .name(request.getName().trim())
                .sortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder())
                .isActive(request.getIsActive() == null || request.getIsActive())
                .build());
        return toResponse(attribute, List.of());
    }

    /** Mã thuộc tính (code) không cho sửa vì có thể đã được dùng trong code / báo cáo */
    @Override
    @Transactional
    public AttributeResponse update(Long id, AttributeRequest request) {
        Attribute attribute = getAttribute(id);
        attribute.setName(request.getName().trim());
        if (request.getSortOrder() != null) {
            attribute.setSortOrder(request.getSortOrder());
        }
        if (request.getIsActive() != null) {
            attribute.setIsActive(request.getIsActive());
        }
        attributeRepository.save(attribute);
        return toResponse(attribute, attributeValueRepository.findAllByAttributeIdInOrderBySortOrderAscIdAsc(List.of(id)));
    }

    @Override
    @Transactional
    public AttributeValueResponse addValue(Long attributeId, AttributeValueRequest request) {
        getAttribute(attributeId);
        String value = request.getValue().trim();
        if (attributeValueRepository.existsByAttributeIdAndValue(attributeId, value)) {
            throw new BusinessException(ErrorCode.ATTRIBUTE_VALUE_EXISTED);
        }
        return toValueResponse(attributeValueRepository.save(AttributeValue.builder()
                .attributeId(attributeId)
                .value(value)
                .sortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder())
                .isActive(request.getIsActive() == null || request.getIsActive())
                .build()));
    }

    @Override
    @Transactional
    public AttributeValueResponse updateValue(Long valueId, AttributeValueRequest request) {
        AttributeValue attributeValue = getValue(valueId);
        String value = request.getValue().trim();
        if (!attributeValue.getValue().equals(value)
                && attributeValueRepository.existsByAttributeIdAndValue(attributeValue.getAttributeId(), value)) {
            throw new BusinessException(ErrorCode.ATTRIBUTE_VALUE_EXISTED);
        }
        attributeValue.setValue(value);
        if (request.getSortOrder() != null) {
            attributeValue.setSortOrder(request.getSortOrder());
        }
        if (request.getIsActive() != null) {
            attributeValue.setIsActive(request.getIsActive());
        }
        return toValueResponse(attributeValueRepository.save(attributeValue));
    }

    @Override
    @Transactional
    public void deactivateValue(Long valueId) {
        AttributeValue attributeValue = getValue(valueId);
        attributeValue.setIsActive(false);
        attributeValueRepository.save(attributeValue);
    }

    private Attribute getAttribute(Long id) {
        return attributeRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.ATTRIBUTE_NOTFOUND));
    }

    private AttributeValue getValue(Long id) {
        return attributeValueRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ATTRIBUTE_VALUE_NOTFOUND));
    }

    private AttributeResponse toResponse(Attribute attribute, List<AttributeValue> values) {
        return AttributeResponse.builder()
                .id(attribute.getId())
                .code(attribute.getCode())
                .name(attribute.getName())
                .sortOrder(attribute.getSortOrder())
                .isActive(attribute.getIsActive())
                .values(values.stream().map(this::toValueResponse).toList())
                .build();
    }

    private AttributeValueResponse toValueResponse(AttributeValue value) {
        return AttributeValueResponse.builder()
                .id(value.getId())
                .attributeId(value.getAttributeId())
                .value(value.getValue())
                .sortOrder(value.getSortOrder())
                .isActive(value.getIsActive())
                .build();
    }
}
