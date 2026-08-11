package com.wedora.backend.auth.service;

import com.wedora.backend.auth.dto.LoginRequest;
import com.wedora.backend.auth.dto.AuthResponse;
import com.wedora.backend.auth.dto.RegisterRequest;
import com.wedora.backend.auth.dto.RegisterResponse;
import com.wedora.backend.auth.security.CustomUserPrincipal;
import com.wedora.backend.auth.security.JwtService;
import com.wedora.backend.shared.exception.DuplicateResourceException;
import com.wedora.backend.shared.storage.CloudinaryImageService;
import com.wedora.backend.shared.storage.ImageStorageSupport;
import com.wedora.backend.shared.storage.ImageUploadResult;
import com.wedora.backend.user.entity.SystemRole;
import com.wedora.backend.user.entity.User;
import com.wedora.backend.user.entity.UserStatus;
import com.wedora.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements IAuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CloudinaryImageService cloudinaryImageService;
    private final ImageStorageSupport imageStorageSupport;

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        return register(request, null);
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request, MultipartFile avatar) {
        validatePasswordConfirmation(request);

        String normalizedEmail = normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email này đã được sử dụng");
        }

        User user = new User();

        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setSystemRole(SystemRole.USER);
        user.setStatus(UserStatus.ACTIVE);

        boolean hasAvatar = avatar != null && !avatar.isEmpty();

        if (hasAvatar) {
            imageStorageSupport.validateImage(avatar);
        }

        User savedUser = userRepository.saveAndFlush(user);

        if (hasAvatar) {
            ImageUploadResult uploadedAvatar = cloudinaryImageService.upload(avatar, buildAvatarFolder(savedUser.getId()));

            try {
                savedUser.setAvatarUrl(uploadedAvatar.url());
                savedUser.setAvatarPublicId(uploadedAvatar.publicId());
                savedUser = userRepository.saveAndFlush(savedUser);
            } catch (RuntimeException exception) {
                imageStorageSupport.deleteImageSafely(uploadedAvatar.publicId());
                throw exception;
            }
        }

        return new RegisterResponse(savedUser.getId(), savedUser.getFullName(), savedUser.getEmail(), "Đăng ký tài khoản thành công");
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
            );
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không chính xác");
        }

        if (!(authentication.getPrincipal() instanceof CustomUserPrincipal principal)) {
            throw new IllegalStateException("Principal đăng nhập không đúng cấu hình");
        }

        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Người dùng không còn tồn tại"));

        return createSession(user);
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        try {
            String email = jwtService.extractUsername(refreshToken);

            User user = userRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> invalidRefreshToken(null));

            CustomUserPrincipal principal = CustomUserPrincipal.from(user);

            if (!principal.isEnabled()
                    || !principal.isAccountNonLocked()
                    || !jwtService.isRefreshTokenValid(refreshToken, principal)) {
                throw invalidRefreshToken(null);
            }

            return createSession(user);
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw invalidRefreshToken(exception);
        }
    }

    private AuthResponse createSession(User user) {
        CustomUserPrincipal principal = CustomUserPrincipal.from(user);

        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);

        AuthResponse.UserSummary userSummary = new AuthResponse.UserSummary(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAvatarUrl()
        );

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds(),
                jwtService.getRefreshTokenExpirationSeconds(),
                userSummary
        );
    }

    private ResponseStatusException invalidRefreshToken(Throwable cause) {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Refresh token đã hết hạn hoặc không hợp lệ",
                cause
        );
    }

    private void validatePasswordConfirmation(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mật khẩu xác nhận không khớp với mật khẩu");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String buildAvatarFolder(Long userId) {
        return "wedding-planner/users/" + userId + "/avatars";
    }
}
