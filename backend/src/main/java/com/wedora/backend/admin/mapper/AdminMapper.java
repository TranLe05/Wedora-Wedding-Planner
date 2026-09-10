package com.wedora.backend.admin.mapper;

import com.wedora.backend.admin.dto.AdminUserResponse;
import com.wedora.backend.admin.dto.AdminWeddingResponse;
import com.wedora.backend.user.entity.User;
import com.wedora.backend.wedding.entity.Wedding;
import org.springframework.stereotype.Component;

@Component
public class AdminMapper {
    public AdminUserResponse toUserResponse(User user) {
        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAvatarUrl(),
                user.getSystemRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }

    public AdminWeddingResponse toWeddingResponse(Wedding wedding, long memberCount) {
        User owner = wedding.getCreatedBy();

        return new AdminWeddingResponse(
                wedding.getId(),
                wedding.getWeddingName(),
                wedding.getWeddingDate(),
                owner != null ? owner.getFullName() : null,
                owner != null ? owner.getEmail() : null,
                wedding.getTotalBudget(),
                wedding.getGuestCountEst(),
                memberCount,
                wedding.getCreatedAt()
        );
    }
}