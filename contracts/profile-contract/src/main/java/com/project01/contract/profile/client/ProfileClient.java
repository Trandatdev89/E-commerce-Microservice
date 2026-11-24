package com.project01.contract.profile.client;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.contract.profile.dto.ProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client gọi profile-service.
 */
@FeignClient(name = "profile-service", contextId = "profileClient", path = "/profile")
public interface ProfileClient {

    @GetMapping("/external/private/{userId}")
    ResponseData<ProfileResponse> getProfileByUserId(@PathVariable("userId") String userId);
}
