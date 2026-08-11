package com.wedora.backend.user.mapper;

import com.wedora.backend.auth.dto.RegisterRequest;
import com.wedora.backend.user.dto.UserResponse;
import com.wedora.backend.user.entity.SystemRole;
import com.wedora.backend.user.entity.User;
import com.wedora.backend.user.entity.UserStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class UserMapper {
    public User toEntity(RegisterRequest request, String encodedPassword) {
        User user = new User();

        user.setFullName(normalizeFullName(request.fullName()));
        user.setEmail(normalizeEmail(request.email()));
        user.setPassword(encodedPassword);
        user.setSystemRole(SystemRole.USER);
        user.setStatus(UserStatus.ACTIVE);

        return user;
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAvatarUrl(),
                user.getSystemRole(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public List<UserResponse> toResponseList(List<User> users) {
        return users.stream().map(this::toResponse).toList();
    }

    private String normalizeFullName(String fullName) {
        return fullName.trim().replaceAll("\\s+", " ");
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
