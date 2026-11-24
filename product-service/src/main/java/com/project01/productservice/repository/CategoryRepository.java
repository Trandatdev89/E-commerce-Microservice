package com.project01.productservice.repository;

import com.project01.productservice.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);

    List<Category> findAllByOrderBySortOrderAscIdAsc();

    List<Category> findAllByIsActiveTrueOrderBySortOrderAscIdAsc();
}
