package com.wedora.backend.membership.mapper;

import com.wedora.backend.membership.dto.InvitationResponse;
import com.wedora.backend.membership.dto.MemberResponse;
import com.wedora.backend.membership.entity.MemberInvitation;
import com.wedora.backend.membership.entity.WeddingMember;
import com.wedora.backend.user.entity.User;
import com.wedora.backend.wedding.entity.Wedding;
import org.springframework.stereotype.Component;

@Component
public class MembershipMapper {
    public MemberResponse toMemberResponse(WeddingMember member) {
        User user = member.getUser();

        return new MemberResponse(
                member.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAvatarUrl(),
                member.getRole(),
                member.getJoinedAt()
        );
    }

    public InvitationResponse toInvitationResponse(MemberInvitation invitation, String token) {
        Wedding wedding = invitation.getWedding();

        return new InvitationResponse(
                invitation.getId(),
                wedding.getId(),
                wedding.getWeddingName(),
                invitation.getInviteeEmail(),
                invitation.getRole(),
                invitation.getStatus(),
                invitation.getExpiresAt(),
                invitation.getCreatedAt(),
                token
        );
    }
}
