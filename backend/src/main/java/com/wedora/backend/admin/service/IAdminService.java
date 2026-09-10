package com.wedora.backend.admin.service;

import com.wedora.backend.admin.dto.AdminStatsResponse;
import com.wedora.backend.admin.dto.AdminUserResponse;
import com.wedora.backend.admin.dto.AdminWeddingResponse;
import com.wedora.backend.admin.dto.PageResponse;
import com.wedora.backend.user.entity.UserStatus;

public interface IAdminService {
    AdminStatsResponse getStats();

    PageResponse<AdminUserResponse> getUsers(String search, int page, int size);

    AdminUserResponse updateUserStatus(Long currentAdminId, Long targetUserId, UserStatus newStatus);

    PageResponse<AdminWeddingResponse> getWeddings(String search, int page, int size);
}