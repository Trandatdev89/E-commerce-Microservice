package com.project01.orderservice.service.impl;

import com.project01.common.core.exception.BusinessException;
import com.project01.contract.cart.client.CartClient;
import com.project01.contract.identity.client.AccountClient;
import com.project01.contract.order.event.OrderCustomer;
import com.project01.contract.order.event.OrderLineItem;
import com.project01.contract.order.event.OrderPlacedEvent;
import com.project01.contract.payment.client.PaymentClient;
import com.project01.contract.payment.dto.CreatePaymentRequest;
import com.project01.contract.payment.dto.PaymentCustomer;
import com.project01.contract.product.client.ProductClient;
import com.project01.contract.product.dto.PurchaseItemRequest;
import com.project01.contract.product.dto.PurchaseItemResponse;
import com.project01.contract.profile.client.ProfileClient;
import com.project01.contract.profile.dto.ProfileResponse;
import com.project01.orderservice.convertor.OrderConvertor;
import com.project01.orderservice.dto.request.OrderRequest;
import com.project01.orderservice.dto.response.OrderResponse;
import com.project01.orderservice.entity.Order;
import com.project01.orderservice.entity.OrderStatusHistory;
import com.project01.orderservice.enums.OrderStatus;
import com.project01.orderservice.exception.ErrorCode;
import com.project01.orderservice.kafka.OrderProducer;
import com.project01.orderservice.repository.CancelReasonRepository;
import com.project01.orderservice.repository.OrderItemRepository;
import com.project01.orderservice.repository.OrderRepository;
import com.project01.orderservice.repository.OrderStatusHistoryRepository;
import com.project01.orderservice.service.OrderService;
import com.project01.orderservice.utils.ReferenceOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import com.project01.contract.cart.client.CartClient;
import com.project01.contract.identity.client.AccountClient;
import com.project01.contract.payment.client.PaymentClient;
import com.project01.contract.product.client.ProductClient;
import com.project01.contract.profile.client.ProfileClient;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final String DEFAULT_CANCEL_REASON = "CUSTOMER_CHANGED_MIND";

    private final AccountClient accountClient;
    private final ProductClient productClient;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final CancelReasonRepository cancelReasonRepository;
    private final OrderConvertor orderConvertor;
    private final ProfileClient profileClient;
    private final PaymentClient paymentClient;
    private final OrderProducer orderProducer;
    private final CartClient cartClient;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest orderRequest) {
        //Kiem tra khach hang ton tai:
        accountClient.getAccountById(orderRequest.getCustomerId()).getData();
        //Lay ra profile cua khach hang bao gom email:
        ProfileResponse profile = profileClient.getProfileByUserId(orderRequest.getCustomerId()).getData();
        //Chot gia tung SKU tu product-service, khong tin gia client gui len:
        List<PurchaseItemResponse> purchases = productClient.purchase(orderRequest.getItems()).getData();
        BigDecimal subtotal = purchases.stream()
                .map(PurchaseItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        //Luu don hang, chi tiet don va lich su trang thai:
        Order order = orderRepository.save(orderConvertor.toOrder(generateOrderCode(), orderRequest, subtotal));
        orderItemRepository.saveAll(purchases.stream()
                .map(purchase -> orderConvertor.toOrderItem(order.getId(), purchase))
                .toList());
        orderStatusHistoryRepository.save(OrderStatusHistory.builder()
                .orderId(order.getId())
                .toStatus(OrderStatus.PENDING)
                .build());

        //Thuc hien thanh toan :
        paymentClient.createPayment(CreatePaymentRequest.builder()
                .orderId(order.getId())
                .orderCode(order.getOrderCode())
                .amount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod())
                .customerId(order.getCustomerId())
                .customer(PaymentCustomer.builder()
                        .id(profile.getUserid())
                        .firstName(profile.getFirstName())
                        .lastName(profile.getLastName())
                        .email(profile.getEmail())
                        .build())
                .build());

        //Xoa san pham trong gio hang sau khi dat hang thanh cong:
        List<Long> skuIds = orderRequest.getItems().stream().map(PurchaseItemRequest::getSkuId).toList();
        cartClient.removeItems(skuIds, orderRequest.getCustomerId());

        orderProducer.sendOrderPlaced(OrderPlacedEvent.builder()
                .customerId(order.getCustomerId())
                .orderCode(order.getOrderCode())
                .paymentMethod(order.getPaymentMethod())
                .totalAmount(order.getTotalAmount())
                .customer(OrderCustomer.builder()
                        .firstName(profile.getFirstName())
                        .lastName(profile.getLastName())
                        .email(profile.getEmail())
                        .build())
                .items(purchases.stream().map(OrderServiceImpl::toLineItem).toList())
                .build());

        return orderConvertor.toOrderResponse(order, orderItemRepository.findAllByOrderId(order.getId()));
    }

    private static OrderLineItem toLineItem(PurchaseItemResponse purchase) {
        return OrderLineItem.builder()
                .skuId(purchase.getSkuId())
                .skuCode(purchase.getSkuCode())
                .productName(purchase.getProductName())
                .skuName(purchase.getSkuName())
                .imageUrl(purchase.getImageUrl())
                .unitPrice(purchase.getUnitPrice())
                .quantity(purchase.getQuantity())
                .lineTotal(purchase.getLineTotal())
                .build();
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByPlacedAtDesc().stream()
                .map(orderConvertor::toOrderResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getOrderByCustomerId(String id) {
        return orderRepository.findAllByCustomerIdOrderByPlacedAtDesc(id).stream()
                .map(orderConvertor::toOrderResponse)
                .toList();
    }

    @Override
    public OrderResponse getOrderByReferenceOrder(String referenceOrder) {
        Order order = orderRepository.findByOrderCode(referenceOrder)
                .orElseThrow(() -> new BusinessException(ErrorCode.REFERENCE_NOTFOUND));
        return orderConvertor.toOrderResponse(order, orderItemRepository.findAllByOrderId(order.getId()));
    }

    /** Hủy đơn thay cho xóa: giữ lại dữ liệu để đối soát, ghi lịch sử trạng thái. */
    @Override
    @Transactional
    public void cancelOrders(List<String> orderCodes, String reasonCode) {
        String reason = reasonCode == null ? DEFAULT_CANCEL_REASON : reasonCode;
        if (!cancelReasonRepository.existsById(reason)) {
            throw new BusinessException(ErrorCode.CANCEL_REASON_NOTFOUND);
        }
        List<Order> orders = orderRepository.findAllByOrderCodeIn(orderCodes);
        for (Order order : orders) {
            if (order.getStatus().isFinal() || order.getStatus() == OrderStatus.SHIPPING) {
                throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL);
            }
            OrderStatus fromStatus = order.getStatus();
            order.setStatus(OrderStatus.CANCELLED);
            order.setCancelReasonCode(reason);
            orderStatusHistoryRepository.save(OrderStatusHistory.builder()
                    .orderId(order.getId())
                    .fromStatus(fromStatus)
                    .toStatus(OrderStatus.CANCELLED)
                    .reasonCode(reason)
                    .build());
        }
        orderRepository.saveAll(orders);
    }

    private String generateOrderCode() {
        String code = ReferenceOrder.generate();
        while (orderRepository.existsByOrderCode(code)) {
            code = ReferenceOrder.generate();
        }
        return code;
    }
}
