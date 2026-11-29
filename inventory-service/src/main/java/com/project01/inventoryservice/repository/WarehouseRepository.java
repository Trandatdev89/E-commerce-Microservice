package com.project01.inventoryservice.repository;

import com.project01.inventoryservice.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    boolean existsByCode(String code);

    List<Warehouse> findAllByOrderByIdAsc();

    List<Warehouse> findAllByIsActiveTrue();
}
