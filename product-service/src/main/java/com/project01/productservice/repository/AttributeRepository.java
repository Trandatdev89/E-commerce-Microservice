package com.project01.productservice.repository;

import com.project01.productservice.entity.Attribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttributeRepository extends JpaRepository<Attribute, Long> {
    boolean existsByCode(String code);

    List<Attribute> findAllByOrderBySortOrderAscIdAsc();

    List<Attribute> findAllByIsActiveTrueOrderBySortOrderAscIdAsc();
}
