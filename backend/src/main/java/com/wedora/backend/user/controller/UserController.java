package com.wedora.backend.user.controller;

import com.wedora.backend.auth.security.CustomUserPrincipal;
import com.wedora.backend.user.dto.UserResponse;
import com.wedora.backend.user.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final IUserService userService;

    @GetMapping("/me")
    public UserResponse getCurrentUser(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return userService.getCurrentUser(principal.getUserId());
    }

    @PutMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponse updateAvatar(@AuthenticationPrincipal CustomUserPrincipal principal, @RequestPart("avatar") MultipartFile avatar) {
        return userService.updateAvatar(principal.getUserId(), avatar);
    }

    @DeleteMapping("/me/avatar")
    public UserResponse deleteAvatar(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return userService.deleteAvatar(principal.getUserId());
    }
}
