package com.project01.paymentservice.service;

import com.project01.common.core.exception.BusinessException;
import com.project01.contract.payment.dto.CreatePaymentRequest;
import com.project01.paymentservice.dto.PaymentResponse;
import com.project01.paymentservice.entity.Payment;
import com.project01.paymentservice.entity.PaymentStatus;
import com.project01.paymentservice.exception.ErrorCode;
import com.project01.paymentservice.kafka.PaymentEventProducer;
import com.project01.contract.payment.event.PaymentCreatedEvent;
import com.project01.paymentservice.repository.PaymentMethodRepository;
import com.project01.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;


@RequiredArgsConstructor
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentEventProducer paymentEventProducer;


    /**
     * Tạo thanh toán cho đơn. idempotency_key = order_code nên order-service gọi lại
     * (retry do timeout...) sẽ nhận lại đúng payment cũ thay vì tạo bản ghi trùng.
     */
    @Transactional
    public Long createPayment(CreatePaymentRequest request) {
        if (request == null) {
            return null;
        }
        var existing = paymentRepository.findByIdempotencyKey(request.getOrderCode());
        if (existing.isPresent()) {
            return existing.get().getId();
        }
        if (request.getPaymentMethod() == null
                || !paymentMethodRepository.existsById(request.getPaymentMethod().name())) {
            throw new BusinessException(ErrorCode.PAYMENT_METHOD_INVALID);
        }

        Payment payment = paymentRepository.save(Payment
                .builder()
                .paymentCode("PAY-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase(Locale.ROOT))
                .orderCode(request.getOrderCode())
                .customerId(request.getCustomerId())
                .paymentMethod(request.getPaymentMethod())
                .amount(request.getAmount())
                .status(PaymentStatus.PENDING)
                .idempotencyKey(request.getOrderCode())
                .build());

        paymentEventProducer.sendPaymentCreated(PaymentCreatedEvent.builder()
                .customerId(request.getCustomerId())
                .orderCode(request.getOrderCode())
                .paymentMethod(request.getPaymentMethod())
                .amount(request.getAmount())
                .customer(request.getCustomer())
                .build());

        return payment.getId();
    }

    public PaymentResponse getPaymentByOrderCode(String orderCode){
        Payment payment = paymentRepository.findTopByOrderCodeOrderByCreatedAtDesc(orderCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOTFOUND));
        return PaymentResponse.builder()
                .id(payment.getId())
                .paymentCode(payment.getPaymentCode())
                .orderCode(payment.getOrderCode())
                .paymentMethod(payment.getPaymentMethod())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .paidAt(payment.getPaidAt())
                .createdDate(payment.getCreatedAt())
                .lastModifiedDate(payment.getUpdatedAt())
                .build();
    }
}
