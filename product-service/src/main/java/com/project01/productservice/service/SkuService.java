package com.project01.productservice.service;

import com.project01.productservice.dto.request.SkuRequest;
import com.project01.contract.product.dto.SkuResponse;
import com.project01.productservice.entity.SkuStatus;

import java.util.List;

public interface SkuService {
    List<SkuResponse> getByProduct(Long productId);

    SkuResponse create(Long productId, SkuRequest request);

    SkuResponse update(Long skuId, SkuRequest request);

    SkuResponse changeStatus(Long skuId, SkuStatus status);

    /** Chi tiết nhiều SKU (giỏ hàng gọi) */
    List<SkuResponse> getByIds(List<Long> skuIds);
}
