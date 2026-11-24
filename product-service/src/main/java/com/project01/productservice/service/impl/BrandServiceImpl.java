package com.project01.productservice.service.impl;

import com.project01.common.core.exception.BusinessException;
import com.project01.productservice.dto.request.BrandRequest;
import com.project01.productservice.dto.response.BrandResponse;
import com.project01.productservice.entity.Brand;
import com.project01.productservice.exception.ErrorCode;
import com.project01.productservice.repository.BrandRepository;
import com.project01.productservice.service.BrandService;
import com.project01.productservice.utils.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;

    @Override
    public List<BrandResponse> getAll(boolean activeOnly) {
        List<Brand> brands = activeOnly
                ? brandRepository.findAllByIsActiveTrueOrderByNameAsc()
                : brandRepository.findAllByOrderByNameAsc();
        return brands.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public BrandResponse create(BrandRequest request) {
        Brand brand = brandRepository.save(Brand.builder()
                .name(request.getName().trim())
                .slug(SlugUtil.toUniqueSlug(request.getName(), brandRepository::existsBySlug))
                .logoUrl(request.getLogoUrl())
                .isActive(request.getIsActive() == null || request.getIsActive())
                .build());
        return toResponse(brand);
    }

    @Override
    @Transactional
    public BrandResponse update(Long id, BrandRequest request) {
        Brand brand = getById(id);
        if (!brand.getName().equals(request.getName().trim())) {
            brand.setSlug(SlugUtil.toUniqueSlug(request.getName(), slug -> brandRepository.existsBySlugAndIdNot(slug, id)));
        }
        brand.setName(request.getName().trim());
        brand.setLogoUrl(request.getLogoUrl());
        if (request.getIsActive() != null) {
            brand.setIsActive(request.getIsActive());
        }
        return toResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        Brand brand = getById(id);
        brand.setIsActive(false);
        brandRepository.save(brand);
    }

    @Override
    public Brand getById(Long id) {
        return brandRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.BRAND_NOTFOUND));
    }

    private BrandResponse toResponse(Brand brand) {
        return BrandResponse.builder()
                .id(brand.getId())
                .name(brand.getName())
                .slug(brand.getSlug())
                .logoUrl(brand.getLogoUrl())
                .isActive(brand.getIsActive())
                .build();
    }
}
