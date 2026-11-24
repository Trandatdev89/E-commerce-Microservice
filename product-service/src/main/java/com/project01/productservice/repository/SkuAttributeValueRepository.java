package com.project01.productservice.repository;

import com.project01.productservice.entity.SkuAttributeValue;
import com.project01.productservice.entity.id.SkuAttributeValueId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SkuAttributeValueRepository extends JpaRepository<SkuAttributeValue, SkuAttributeValueId> {
    List<SkuAttributeValue> findAllBySkuIdIn(Collection<Long> skuIds);

    @Modifying
    @Query("delete from SkuAttributeValue sav where sav.skuId = :skuId")
    void deleteAllBySkuId(@Param("skuId") Long skuId);
}
