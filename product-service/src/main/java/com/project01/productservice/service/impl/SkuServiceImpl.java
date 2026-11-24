package com.project01.productservice.service.impl;

import com.project01.common.core.exception.BusinessException;
import com.project01.productservice.dto.request.SkuRequest;
import com.project01.contract.product.dto.SkuResponse;
import com.project01.productservice.entity.*;
import com.project01.productservice.exception.ErrorCode;
import com.project01.productservice.mapper.ProductMapper;
import com.project01.productservice.repository.AttributeValueRepository;
import com.project01.productservice.repository.ProductRepository;
import com.project01.productservice.repository.SkuAttributeValueRepository;
import com.project01.productservice.repository.SkuRepository;
import com.project01.productservice.service.SkuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkuServiceImpl implements SkuService {

    private final SkuRepository skuRepository;
    private final ProductRepository productRepository;
    private final SkuAttributeValueRepository skuAttributeValueRepository;
    private final AttributeValueRepository attributeValueRepository;
    private final ProductMapper productMapper;

    @Override
    public List<SkuResponse> getByProduct(Long productId) {
        findProduct(productId);
        return productMapper.toSkuResponses(skuRepository.findAllByProductIdOrderByIdAsc(productId));
    }

    @Override
    @Transactional
    public SkuResponse create(Long productId, SkuRequest request) {
        findProduct(productId);
        if (skuRepository.existsBySkuCode(request.getSkuCode().trim())) {
            throw new BusinessException(ErrorCode.SKU_CODE_EXISTED);
        }
        Set<Long> valueIds = validateAttributeValues(productId, null, request.getAttributeValueIds());

        Sku sku = Sku.builder().productId(productId).status(SkuStatus.ACTIVE).build();
        applyRequest(sku, request);
        sku = skuRepository.save(sku);
        saveAttributeValues(sku.getId(), valueIds);
        recalculatePriceRange(productId);
        return productMapper.toSkuResponses(List.of(sku)).get(0);
    }

    @Override
    @Transactional
    public SkuResponse update(Long skuId, SkuRequest request) {
        Sku sku = findSku(skuId);
        if (skuRepository.existsBySkuCodeAndIdNot(request.getSkuCode().trim(), skuId)) {
            throw new BusinessException(ErrorCode.SKU_CODE_EXISTED);
        }
        Set<Long> valueIds = validateAttributeValues(sku.getProductId(), skuId, request.getAttributeValueIds());

        applyRequest(sku, request);
        skuRepository.save(sku);
        skuAttributeValueRepository.deleteAllBySkuId(skuId);
        saveAttributeValues(skuId, valueIds);
        recalculatePriceRange(sku.getProductId());
        return productMapper.toSkuResponses(List.of(sku)).get(0);
    }

    @Override
    @Transactional
    public SkuResponse changeStatus(Long skuId, SkuStatus status) {
        Sku sku = findSku(skuId);
        sku.setStatus(status);
        skuRepository.save(sku);
        recalculatePriceRange(sku.getProductId());
        return productMapper.toSkuResponses(List.of(sku)).get(0);
    }

    @Override
    public List<SkuResponse> getByIds(List<Long> skuIds) {
        return productMapper.toSkuResponses(skuRepository.findAllById(skuIds));
    }

    /**
     * Tính lại min_price / max_price của sản phẩm từ các SKU ACTIVE.
     * Gọi sau mọi thay đổi giá / trạng thái SKU để bộ lọc và sắp xếp theo giá luôn đúng.
     */
    private void recalculatePriceRange(Long productId) {
        Product product = findProduct(productId);
        List<BigDecimal> activePrices = skuRepository.findAllByProductIdOrderByIdAsc(productId).stream()
                .filter(sku -> sku.getStatus() == SkuStatus.ACTIVE)
                .map(Sku::getPrice)
                .toList();
        product.setMinPrice(activePrices.stream().min(BigDecimal::compareTo).orElse(null));
        product.setMaxPrice(activePrices.stream().max(BigDecimal::compareTo).orElse(null));
        productRepository.save(product);
    }

    /**
     * - Mọi giá trị phải tồn tại và đang dùng.
     * - Mỗi thuộc tính chỉ 1 giá trị (không có SKU vừa Đỏ vừa Đen).
     * - Trong cùng sản phẩm không có 2 SKU trùng tổ hợp thuộc tính (vd 2 SKU cùng Đỏ / L).
     */
    private Set<Long> validateAttributeValues(Long productId, Long currentSkuId, List<Long> attributeValueIds) {
        Set<Long> valueIds = attributeValueIds == null ? Set.of() : new LinkedHashSet<>(attributeValueIds);
        if (valueIds.isEmpty()) {
            return valueIds;
        }
        List<AttributeValue> values = attributeValueRepository.findAllById(valueIds);
        if (values.size() != valueIds.size() || values.stream().anyMatch(value -> !Boolean.TRUE.equals(value.getIsActive()))) {
            throw new BusinessException(ErrorCode.ATTRIBUTE_VALUE_NOTFOUND);
        }
        long distinctAttributes = values.stream().map(AttributeValue::getAttributeId).distinct().count();
        if (distinctAttributes != values.size()) {
            throw new BusinessException(ErrorCode.SKU_ATTRIBUTE_DUPLICATED);
        }

        List<Long> otherSkuIds = skuRepository.findAllByProductIdOrderByIdAsc(productId).stream()
                .map(Sku::getId)
                .filter(id -> !id.equals(currentSkuId))
                .toList();
        Map<Long, Set<Long>> combinationBySku = skuAttributeValueRepository.findAllBySkuIdIn(otherSkuIds).stream()
                .collect(Collectors.groupingBy(SkuAttributeValue::getSkuId,
                        Collectors.mapping(SkuAttributeValue::getAttributeValueId, Collectors.toSet())));
        if (combinationBySku.containsValue(valueIds)) {
            throw new BusinessException(ErrorCode.SKU_VARIANT_EXISTED);
        }
        return valueIds;
    }

    private void applyRequest(Sku sku, SkuRequest request) {
        if (request.getCompareAtPrice() != null && request.getCompareAtPrice().compareTo(request.getPrice()) < 0) {
            throw new BusinessException(ErrorCode.PRICE_INVALID);
        }
        sku.setSkuCode(request.getSkuCode().trim());
        sku.setName(request.getName().trim());
        sku.setPrice(request.getPrice());
        sku.setCompareAtPrice(request.getCompareAtPrice());
        sku.setWeightGram(request.getWeightGram());
    }

    private void saveAttributeValues(Long skuId, Set<Long> valueIds) {
        skuAttributeValueRepository.saveAll(valueIds.stream()
                .map(valueId -> SkuAttributeValue.builder().skuId(skuId).attributeValueId(valueId).build())
                .toList());
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOTFOUND));
    }

    private Sku findSku(Long id) {
        return skuRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.SKU_NOTFOUND));
    }
}
