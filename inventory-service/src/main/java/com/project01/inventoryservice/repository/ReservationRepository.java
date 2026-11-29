package com.project01.inventoryservice.repository;

import com.project01.contract.inventory.ReservationStatus;
import com.project01.inventoryservice.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findAllByOrderCodeOrderByIdAsc(String orderCode);

    /** Mã các đơn có giữ hàng đã quá hạn mà vẫn RESERVED - job sẽ nhả */
    @Query("SELECT DISTINCT r.orderCode FROM Reservation r WHERE r.status = :status AND r.expiresAt < :now")
    List<String> findExpiredOrderCodes(@Param("status") ReservationStatus status, @Param("now") LocalDateTime now);
}
