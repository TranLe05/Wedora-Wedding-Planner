package com.wedora.backend.auth.service;

import com.wedora.backend.auth.dto.LoginRequest;
import com.wedora.backend.auth.dto.AuthResponse;
import com.wedora.backend.auth.dto.RegisterRequest;
import com.wedora.backend.auth.dto.RegisterResponse;
import org.springframework.web.multipart.MultipartFile;

public interface IAuthService {
    RegisterResponse register(RegisterRequest request);

    RegisterResponse register(RegisterRequest request, MultipartFile avatar);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(String refreshToken);
}
