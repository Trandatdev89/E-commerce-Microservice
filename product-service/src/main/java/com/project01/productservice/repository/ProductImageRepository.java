package com.project01.productservice.repository;

import com.project01.productservice.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    List<ProductImage> findAllByProductIdInOrderBySortOrderAscIdAsc(Collection<Long> productIds);

    int countByProductId(Long productId);

    Optional<ProductImage> findByIdAndProductId(Long id, Long productId);
}
