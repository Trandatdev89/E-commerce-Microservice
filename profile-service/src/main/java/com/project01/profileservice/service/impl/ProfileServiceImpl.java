package com.project01.profileservice.service.impl;

import com.project01.common.core.exception.BusinessException;
import com.project01.contract.profile.dto.ProfileResponse;
import com.project01.profileservice.dto.request.CreateProfileRequest;
import com.project01.profileservice.dto.request.UpdateProfileRequest;
import com.project01.profileservice.entity.ProfileEntity;
import com.project01.profileservice.exception.ErrorCode;
import com.project01.profileservice.repository.ProfileRepository;
import com.project01.profileservice.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final ModelMapper modelMapper;

    @Override
    public void createProfile(CreateProfileRequest request) {
        // Idempotent: identity-service có thể gọi lại khi lần trước lỗi giữa chừng, không tạo hồ sơ trùng
        if (profileRepository.findByUserid(request.getUserid()).isPresent()) {
            return;
        }
        ProfileEntity profileEntity = modelMapper.map(request, ProfileEntity.class);
        profileRepository.save(profileEntity);
    }

    @Override
    public List<ProfileResponse> getAllProfiles() {
        List<ProfileEntity> profileEntities = profileRepository.findAll();
        List<ProfileResponse> profiles = new ArrayList<>();
        for (ProfileEntity profileEntity : profileEntities) {
            profiles.add(modelMapper.map(profileEntity, ProfileResponse.class));
        }
        return profiles;
    }

    @Override
    public ProfileResponse getProfileByUserId(String id) {
        ProfileResponse profile = modelMapper.map(profileRepository.findByUserid(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOTFOUND)), ProfileResponse.class);
        return profile;
    }

    @Override
    public ProfileResponse updateProfile(String userId, UpdateProfileRequest request) {
        ProfileEntity profile = profileRepository.findByUserid(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOTFOUND));
        // Sửa trên document đang có (giữ nguyên id, userid); trước đây map sang entity mới nên bị mất id -> tạo bản ghi trùng
        if (request.getFirstName() != null) profile.setFirstName(request.getFirstName());
        if (request.getLastName() != null) profile.setLastName(request.getLastName());
        if (request.getEmail() != null) profile.setEmail(request.getEmail());
        if (request.getPhone() != null) profile.setPhone(request.getPhone());
        if (request.getAddress() != null) profile.setAddress(request.getAddress());
        return modelMapper.map(profileRepository.save(profile), ProfileResponse.class);
    }
}
