package com.project01.inventoryservice.job;

import com.project01.contract.inventory.ReservationStatus;
import com.project01.inventoryservice.repository.ReservationRepository;
import com.project01.inventoryservice.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Định kỳ nhả các giữ hàng quá hạn (khách bỏ dở thanh toán) để hàng quay lại bán được.
 * Mỗi đơn xử lý trong 1 transaction riêng: 1 đơn lỗi không chặn các đơn khác.
 * Chạy nhiều instance cũng an toàn vì releaseIfExpired khóa dòng tồn kho và kiểm tra lại trạng thái.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationExpiryJob {

    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    @Scheduled(fixedDelayString = "${inventory.reservation.release-interval-ms:60000}")
    public void releaseExpired() {
        List<String> orderCodes = reservationRepository.findExpiredOrderCodes(ReservationStatus.RESERVED, LocalDateTime.now());
        for (String orderCode : orderCodes) {
            try {
                reservationService.releaseIfExpired(orderCode);
            } catch (Exception e) {
                log.error("Failed to release expired reservation of order {}", orderCode, e);
            }
        }
    }
}
