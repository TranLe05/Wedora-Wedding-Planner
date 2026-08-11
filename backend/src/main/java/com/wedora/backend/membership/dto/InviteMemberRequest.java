package com.wedora.backend.membership.dto;

import com.wedora.backend.membership.entity.MemberRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InviteMemberRequest(
        @NotBlank
        @Email
        String email,

        @NotNull
        MemberRole role
) {
}