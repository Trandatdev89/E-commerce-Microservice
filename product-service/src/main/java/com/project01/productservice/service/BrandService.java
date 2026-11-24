package com.project01.productservice.service;

import com.project01.productservice.dto.request.BrandRequest;
import com.project01.productservice.dto.response.BrandResponse;
import com.project01.productservice.entity.Brand;

import java.util.List;

public interface BrandService {
    List<BrandResponse> getAll(boolean activeOnly);

    BrandResponse create(BrandRequest request);

    BrandResponse update(Long id, BrandRequest request);

    /** Ẩn thương hiệu (không xóa cứng) */
    void deactivate(Long id);

    Brand getById(Long id);
}
