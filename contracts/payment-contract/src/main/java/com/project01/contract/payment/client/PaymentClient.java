package com.project01.contract.payment.client;

import com.project01.contract.payment.dto.CreatePaymentRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Feign client gọi payment-service.
 */
@FeignClient(name = "payment-service", contextId = "paymentClient", path = "/payment")
public interface PaymentClient {

    /** Trả về id thanh toán; gọi lại với cùng orderCode sẽ nhận lại thanh toán cũ */
    @PostMapping("/create")
    Long createPayment(@RequestBody CreatePaymentRequest request);
}
