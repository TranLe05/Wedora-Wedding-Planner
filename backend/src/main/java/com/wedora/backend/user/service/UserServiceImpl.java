package com.wedora.backend.user.service;

import com.wedora.backend.shared.storage.ImageUploadResult;
import com.wedora.backend.user.dto.UserResponse;
import com.wedora.backend.user.entity.User;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.user.mapper.UserMapper;
import com.wedora.backend.user.repository.UserRepository;
import com.wedora.backend.shared.storage.CloudinaryImageService;
import com.wedora.backend.shared.storage.ImageStorageSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements IUserService{
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final CloudinaryImageService cloudinaryImageService;
    private final ImageStorageSupport imageStorageSupport;

    @Override
    public UserResponse getCurrentUser(Long currentUserId) {
        User user = getUserById(currentUserId);

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateAvatar(Long currentUserId, MultipartFile avatar) {
        User user = getUserById(currentUserId);
        String oldPublicId = user.getAvatarPublicId();

        imageStorageSupport.validateImage(avatar);

        ImageUploadResult uploadedImage = cloudinaryImageService.upload(avatar, buildAvatarFolder(currentUserId));

        UserResponse response;

        try {
            user.setAvatarUrl(uploadedImage.url());
            user.setAvatarPublicId(uploadedImage.publicId());

            User savedUser = userRepository.saveAndFlush(user);

            response = userMapper.toResponse(savedUser);
        } catch (RuntimeException exception) {
            imageStorageSupport.deleteImageSafely(uploadedImage.publicId());
            throw exception;
        }

        imageStorageSupport.deleteOldImageSafely(oldPublicId, uploadedImage.publicId());
        return response;
    }

    @Override
    @Transactional
    public UserResponse deleteAvatar(Long currentUserId) {
        User user = getUserById(currentUserId);
        String oldAvatarUrl = user.getAvatarUrl();
        String oldPublicId = user.getAvatarPublicId();

        if ((oldAvatarUrl == null || oldAvatarUrl.isBlank()) && (oldPublicId == null || oldPublicId.isBlank())) {
            return userMapper.toResponse(user);
        }

        user.setAvatarUrl(null);
        user.setAvatarPublicId(null);

        User savedUser = userRepository.saveAndFlush(user);

        imageStorageSupport.deleteImageSafely(oldPublicId);

        return userMapper.toResponse(savedUser);
    }

    private User getUserById(Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Người dùng chưa đăng nhập");
        }

        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Người dùng", userId));
    }

    private String buildAvatarFolder(Long userId) {
        return "wedding-planner/users/" + userId + "/avatars";
    }
}
