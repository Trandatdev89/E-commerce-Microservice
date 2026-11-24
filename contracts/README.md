# contracts/ — hợp đồng giữa các service

Mỗi service **sở hữu** một contract module, chứa đúng những gì service khác cần để nói chuyện với nó:

| Module | Package | Nội dung | Ai dùng |
|---|---|---|---|
| `identity-contract` | `com.project01.contract.identity` | `IdentityTopics`, event `OtpRequestedEvent`, `AccountVerifiedEvent`, `NewDeviceLoginEvent`, `AccountResponse`, Feign `AccountClient` | identity (gửi), profile, notification, order |
| `profile-contract` | `com.project01.contract.profile` | `ProfileResponse`, Feign `ProfileClient` | profile, order |
| `product-contract` | `com.project01.contract.product` | `PurchaseItemRequest/Response`, `SkuResponse`, `SkuAttributeResponse`, Feign `ProductClient` | product, cart, order |
| `cart-contract` | `com.project01.contract.cart` | Feign `CartClient` | order |
| `payment-contract` | `com.project01.contract.payment` | `PaymentMethod`, `PaymentTopics`, `CreatePaymentRequest`, `PaymentCustomer`, event `PaymentCreatedEvent`, Feign `PaymentClient` | payment, order, notification |
| `order-contract` | `com.project01.contract.order` | `OrderTopics`, event `OrderPlacedEvent` (+ `OrderCustomer`, `OrderLineItem`) | order (gửi), notification |

## Quy tắc

1. **Chỉ chứa hình dạng dữ liệu**: DTO, event, interface Feign, tên topic. Không entity, không service, không logic.
2. **Giữ tương thích ngược**: chỉ thêm field mới; không xóa / đổi tên field đang dùng (bên nhận cũ vẫn chạy, Jackson bỏ qua field lạ).
3. **Đổi tên / đổi package của class event = đổi header `__TypeId__` của Kafka**: message cũ còn trong topic sẽ không đọc được. Làm khi topic đã đọc hết, hoặc chuyển sang type mapping.
4. Interface Feign nằm ngoài package của service nên phải khai rõ: `@EnableFeignClients(clients = {ProductClient.class, ...})`.
5. Token được chuyển tiếp tự động nhờ `AuthenticationRequestInterceptor` (common-feign); không cần khai `configuration` trong `@FeignClient`.

## Dùng trong service

```xml
<dependency>
    <groupId>com.project01</groupId>
    <artifactId>product-contract</artifactId>
</dependency>
```

```java
@EnableFeignClients(clients = ProductClient.class)
...
List<PurchaseItemResponse> lines = productClient.purchase(items).getData();
```
