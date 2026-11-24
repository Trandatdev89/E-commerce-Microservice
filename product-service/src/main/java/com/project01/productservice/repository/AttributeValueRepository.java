package com.project01.productservice.repository;

import com.project01.productservice.entity.AttributeValue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AttributeValueRepository extends JpaRepository<AttributeValue, Long> {
    List<AttributeValue> findAllByAttributeIdInOrderBySortOrderAscIdAsc(Collection<Long> attributeIds);

    boolean existsByAttributeIdAndValue(Long attributeId, String value);
}
