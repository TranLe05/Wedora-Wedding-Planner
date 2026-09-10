package com.wedora.backend.admin.controller;

import com.wedora.backend.admin.dto.AdminStatsResponse;
import com.wedora.backend.admin.dto.AdminUserResponse;
import com.wedora.backend.admin.dto.AdminWeddingResponse;
import com.wedora.backend.admin.dto.PageResponse;
import com.wedora.backend.admin.dto.UpdateUserStatusRequest;
import com.wedora.backend.admin.service.IAdminService;
import com.wedora.backend.auth.security.CustomUserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final IAdminService adminService;

    @GetMapping("/stats")
    public AdminStatsResponse getStats() {
        return adminService.getStats();
    }

    @GetMapping("/users")
    public PageResponse<AdminUserResponse> getUsers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminService.getUsers(search, page, size);
    }

    @PatchMapping("/users/{id}/status")
    public AdminUserResponse updateUserStatus(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request) {
        return adminService.updateUserStatus(principal.getUserId(), id, request.status());
    }

    @GetMapping("/weddings")
    public PageResponse<AdminWeddingResponse> getWeddings(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminService.getWeddings(search, page, size);
    }
}