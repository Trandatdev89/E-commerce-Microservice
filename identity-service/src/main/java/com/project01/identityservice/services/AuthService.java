package com.project01.identityservice.services;

import com.project01.identityservice.dto.request.LoginRequest;
import com.project01.identityservice.dto.request.LogoutRequest;
import com.project01.identityservice.dto.request.RefreshTokenRequest;
import com.project01.identityservice.dto.response.TokenResponse;
import com.project01.identityservice.dto.response.IntrospectTokenResponse;
import com.project01.identityservice.dto.request.RegisterRequest;
import com.project01.identityservice.dto.response.RegisterResponse;

public interface AuthService {
    RegisterResponse createAccount(RegisterRequest registerRequest);

    void verifyAccount(String userId, String code);

    void resendOtp(String email);

    TokenResponse login(LoginRequest request, ClientInfo clientInfo);

    TokenResponse refreshToken(RefreshTokenRequest request, ClientInfo clientInfo);

    void logout(LogoutRequest request);

    IntrospectTokenResponse introspect(String accessToken);

    record ClientInfo(String userAgent, String ipAddress) {
    }
}
