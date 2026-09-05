package com.wedora.backend.guest.dto;

import com.wedora.backend.guest.entity.GuestSide;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GuestRequest(
        @NotBlank(message = "Tên khách mời không được đế trống nhé")
        String fullName,

        String phone,

        @NotNull(message = "Vui lòng chọn bên khách mời")
        GuestSide side,

        String groupName,

        Long tableId,

        String note,

        boolean isInvitationSent,

        Long version
) {

}