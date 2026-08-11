package com.wedora.backend.user.service;

import com.wedora.backend.user.dto.UserResponse;
import org.springframework.web.multipart.MultipartFile;

public interface IUserService {
    UserResponse getCurrentUser(Long currentUserId);

    UserResponse updateAvatar(Long currentUserId, MultipartFile avatar);

    UserResponse deleteAvatar(Long currentUserId);
}
