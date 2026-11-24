package com.project01.productservice.repository;

import com.project01.productservice.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);

    List<Brand> findAllByOrderByNameAsc();

    List<Brand> findAllByIsActiveTrueOrderByNameAsc();
}
