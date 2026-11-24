package com.project01.contract.payment.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Thông tin khách hàng gửi kèm khi tạo thanh toán / trong event thanh toán. (Tên cũ: Customer, ProfileDTO bên order)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCustomer {
    private String id;
    private String firstName;
    private String lastName;

    @NotNull(message = "Email khách hàng không được để trống")
    @Email(message = "Email khách hàng không đúng định dạng")
    private String email;
}
