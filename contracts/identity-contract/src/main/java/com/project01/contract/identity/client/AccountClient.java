package com.project01.contract.identity.client;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.contract.identity.dto.AccountResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client gọi identity-service (tên đăng ký trên Eureka). Token của người dùng tự được chuyển tiếp nhờ
 * AuthenticationRequestInterceptor trong common-feign.
 * Service dùng: khai @EnableFeignClients(clients = AccountClient.class).
 */
@FeignClient(name = "identity-service", contextId = "accountClient", path = "/identity")
public interface AccountClient {

    @GetMapping("/account/{id}")
    ResponseData<AccountResponse> getAccountById(@PathVariable("id") String id);
}
