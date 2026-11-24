package com.project01.profileservice.controller;

import com.project01.common.core.dto.response.ResponseData;
import com.project01.contract.profile.dto.ProfileResponse;
import com.project01.profileservice.dto.request.UpdateProfileRequest;
import com.project01.profileservice.service.ProfileService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/external")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping(value = "/private/all")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @Operation(summary = "Lây thông tin cá nhân của nhiều người dùng",
            description = "Lây thông tin cá nhân của nhiều người dùng")
    public ResponseData<List<ProfileResponse>> getAllProfiles() {
        return new ResponseData<List<ProfileResponse>>().success(profileService.getAllProfiles());
    }

    @GetMapping(value = "/private/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CLIENT')")
    @Operation(summary = "Lây thông tin cá nhân của người dùng theo ID",
            description = "Lây thông tin cá nhân của người dùng theo ID")
    public ResponseData<ProfileResponse> getProfileByUserId(@PathVariable(name = "id") String id) {
        return new ResponseData<ProfileResponse>().success(profileService.getProfileByUserId(id));
    }

    @PatchMapping(value = "/private/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','CLIENT')")
    @Operation(summary = "API dùng để cập nhập người dùng theo ID",
            description = "API dùng để tìm kiếm người dùng theo ID")
    public ResponseData<ProfileResponse> updateProfile(@PathVariable(name = "userId") String userId,@Valid @RequestBody UpdateProfileRequest request) {
        return new ResponseData<ProfileResponse>().success(profileService.updateProfile(userId, request));
    }

}
