package com.wedora.backend.membership.dto;

import com.wedora.backend.membership.entity.MemberRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(
        @NotNull
        MemberRole role
) {
}