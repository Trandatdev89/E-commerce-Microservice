package com.project01.contract.inventory.dto;

import com.project01.contract.inventory.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Kết quả giữ hàng của 1 đơn */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private String orderCode;
    private ReservationStatus status;
    /** Quá thời điểm này mà chưa xác nhận thì job tự nhả hàng */
    private LocalDateTime expiresAt;
    @Builder.Default
    private List<ReservationLineResponse> lines = new ArrayList<>();
}
