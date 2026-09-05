package com.wedora.backend.guest.dto;

import com.wedora.backend.guest.entity.GuestSide;

public record GuestImportDTO(
        String fullName,
        String phone,
        GuestSide side,
        String groupName,
        boolean isInvitationSent,
        String note
) {
    
}