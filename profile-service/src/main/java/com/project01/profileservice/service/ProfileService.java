package com.project01.profileservice.service;

import com.project01.contract.profile.dto.ProfileResponse;
import com.project01.profileservice.dto.request.CreateProfileRequest;
import com.project01.profileservice.dto.request.UpdateProfileRequest;


import java.util.List;

public interface ProfileService {
    void createProfile(CreateProfileRequest request);
    List<ProfileResponse> getAllProfiles();
    ProfileResponse getProfileByUserId(String id);
    ProfileResponse updateProfile(String userId, UpdateProfileRequest request);
}
