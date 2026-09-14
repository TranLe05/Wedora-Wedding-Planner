package com.wedora.backend.guest.dto;

import com.wedora.backend.guest.entity.GuestSide;

public record GuestResponse(
        Long id,
        String fullName,
        String phone,
        GuestSide side,
        Long groupId,
        String groupName,
        Long tableId,
        String tableName,
        String note,
        boolean isInvitationSent,
        Long version
) {

}