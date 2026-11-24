package com.project01.contract.order.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Người đặt hàng trong event đặt hàng.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCustomer {
    private String firstName;
    private String lastName;
    private String email;
}
