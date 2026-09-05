package com.wedora.backend.invitation.mapper;

import com.wedora.backend.invitation.dto.OnlineInvitationResponse;
import com.wedora.backend.invitation.entity.OnlineInvitation;
import org.springframework.stereotype.Component;

@Component
public class InvitationMapper {
    public OnlineInvitationResponse toResponse(OnlineInvitation inv) {
        String finalCoverImageUrl = inv.getCoverImageUrl() != null
                ? inv.getCoverImageUrl()
                : inv.getWedding().getCoupleAvatarUrl();

        return new OnlineInvitationResponse(
                inv.getId(),
                inv.getTitle(),
                inv.getMessage(),
                inv.getDate(),
                inv.getTime(),
                inv.getLocation(),
                inv.getTemplateKey(),
                inv.getCustomData(),
                finalCoverImageUrl,
                inv.getPublicSlug(),
                inv.getStatus(),
                inv.getVersion()
        );
    }
}