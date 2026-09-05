package com.wedora.backend.membership.service;

import com.wedora.backend.membership.dto.*;
import com.wedora.backend.membership.entity.*;
import com.wedora.backend.membership.mapper.MembershipMapper;
import com.wedora.backend.membership.repository.MemberInvitationRepository;
import com.wedora.backend.membership.repository.WeddingMemberRepository;
import com.wedora.backend.shared.exception.DuplicateResourceException;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.user.entity.User;
import com.wedora.backend.user.repository.UserRepository;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.wedding.service.WeddingAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MembershipService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final WeddingMemberRepository memberRepository;
    private final MemberInvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final WeddingAccessService weddingAccessService;
    private final MembershipMapper membershipMapper;

    public List<MemberResponse> getMembers(Long weddingId, Long userId) {
        weddingAccessService.requireMember(weddingId, userId);

        return memberRepository.findAllByWeddingIdOrderByJoinedAtAsc(weddingId).stream().map(membershipMapper::toMemberResponse).toList();
    }

    @Transactional
    public List<InvitationResponse> getWeddingInvitations(Long weddingId, Long userId) {
        weddingAccessService.requireOwner(weddingId, userId);
        expireOldInvitations(invitationRepository.findAllByWeddingIdOrderByCreatedAtDesc(weddingId));

        return invitationRepository.findAllByWeddingIdOrderByCreatedAtDesc(weddingId).stream().map(i -> membershipMapper.toInvitationResponse(i, null)).toList();
    }

    @Transactional
    public List<InvitationResponse> getMyInvitations(String email) {
        List<MemberInvitation> invitations = invitationRepository.findAllByInviteeEmailIgnoreCaseAndStatusOrderByCreatedAtDesc(email, InvitationStatus.PENDING);
        expireOldInvitations(invitations);

        return invitationRepository.findAllByInviteeEmailIgnoreCaseAndStatusOrderByCreatedAtDesc(email, InvitationStatus.PENDING)
                .stream().map(i -> membershipMapper.toInvitationResponse(i, null)).toList();
    }

    @Transactional
    public InvitationResponse invite(Long weddingId, Long userId, InviteMemberRequest request) {
        WeddingMember owner = weddingAccessService.requireOwner(weddingId, userId);

        if (request.role() == MemberRole.OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể mời trực tiếp vai trò OWNER");
        }

        if (request.role() == MemberRole.PARTNER) {
            long partnerCount = memberRepository.countByWeddingIdAndRole(weddingId, MemberRole.PARTNER);
            boolean hasPendingPartner = invitationRepository.existsByWeddingIdAndRoleAndStatusAndExpiresAtAfter(
                    weddingId, MemberRole.PARTNER, InvitationStatus.PENDING, LocalDateTime.now()
            );
            if (partnerCount > 0 || hasPendingPartner) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Kế hoạch này đã có Partner hoặc đang có lời mời Partner chờ xác nhận");
            }
        }

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            if (memberRepository.existsByWeddingIdAndUserId(weddingId, user.getId())) {
                throw new DuplicateResourceException("Người dùng đã là thành viên của kế hoạch");
            }
        });

        if (invitationRepository.existsByWeddingIdAndInviteeEmailIgnoreCaseAndStatusAndExpiresAtAfter(weddingId, email, InvitationStatus.PENDING, LocalDateTime.now())) {
            throw new DuplicateResourceException("Email này đã có lời mời còn hiệu lực");
        }

        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        MemberInvitation invitation = new MemberInvitation();

        invitation.setWedding(owner.getWedding());
        invitation.setInvitedBy(owner.getUser());
        invitation.setInviteeEmail(email);
        invitation.setRole(request.role());
        invitation.setTokenHash(hash(rawToken));
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setExpiresAt(LocalDateTime.now().plusDays(7));

        return membershipMapper.toInvitationResponse(invitationRepository.save(invitation), rawToken);
    }

    @Transactional
    public MemberResponse accept(Long invitationId, Long userId, String email) {
        MemberInvitation invitation = requireInvitationForEmail(invitationId, email);

        return acceptInvitation(invitation, userId);
    }

    @Transactional
    public MemberResponse acceptByToken(String token, Long userId, String email) {
        return acceptInvitation(requireInvitationByToken(token, email), userId);
    }

    @Transactional
    public void reject(Long invitationId, String email) {
        MemberInvitation invitation = requireInvitationForEmail(invitationId, email);

        requirePending(invitation);
        invitation.setStatus(InvitationStatus.REJECTED);
        invitationRepository.save(invitation);
    }

    @Transactional
    public void rejectByToken(String token, String email) {
        MemberInvitation invitation = requireInvitationByToken(token, email);

        requirePending(invitation);
        invitation.setStatus(InvitationStatus.REJECTED);
        invitationRepository.save(invitation);
    }

    @Transactional
    public MemberResponse changeRole(Long weddingId, Long memberId, Long userId, UpdateMemberRoleRequest request) {
        weddingAccessService.requireOwner(weddingId, userId);
        WeddingMember member = requireMemberInWedding(weddingId, memberId);

        if (member.getRole() == MemberRole.OWNER || request.role() == MemberRole.OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể thay đổi vai trò OWNER qua endpoint này");
        }

        member.setRole(request.role());

        return membershipMapper.toMemberResponse(memberRepository.save(member));
    }

    @Transactional
    public void removeMember(Long weddingId, Long memberId, Long userId) {
        weddingAccessService.requireOwner(weddingId, userId);
        WeddingMember member = requireMemberInWedding(weddingId, memberId);

        if (member.getRole() == MemberRole.OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể xóa OWNER khỏi kế hoạch");
        }

        memberRepository.delete(member);
    }

    @Transactional
    public void revokeInvitation(Long weddingId, Long invitationId, Long userId) {
        weddingAccessService.requireOwner(weddingId, userId);
        MemberInvitation invitation = invitationRepository.findById(invitationId).filter(
                i -> i.getWedding().getId().equals(weddingId)).orElseThrow(() ->
                new ResourceNotFoundException("Lời mời", invitationId));

        requirePending(invitation);
        invitation.setStatus(InvitationStatus.REVOKED);
        invitationRepository.save(invitation);
    }

    private MemberResponse acceptInvitation(MemberInvitation invitation, Long userId) {
        requirePending(invitation);
        WeddingMember existing = memberRepository.findByWeddingIdAndUserId(invitation.getWedding().getId(), userId).orElse(null);

        if (existing == null) {
            User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Người dùng", userId));
            existing = new WeddingMember();

            existing.setWedding(invitation.getWedding());
            existing.setUser(user);
            existing.setRole(invitation.getRole());
            existing = memberRepository.save(existing);
        }

        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitationRepository.save(invitation);

        return membershipMapper.toMemberResponse(existing);
    }

    private MemberInvitation requireInvitationByToken(String token, String email) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token lời mời không được để trống");
        }

        MemberInvitation invitation = invitationRepository.findByTokenHash(hash(token)).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Lời mời không tồn tại"));

        if (!invitation.getInviteeEmail().equalsIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Lời mời không thuộc tài khoản này");
        }

        return invitation;
    }

    private WeddingMember requireMemberInWedding(Long weddingId, Long memberId) {
        return memberRepository.findById(memberId).filter(m -> m.getWedding().getId().equals(weddingId))
                .orElseThrow(() -> new ResourceNotFoundException("Thành viên", memberId));
    }

    private MemberInvitation requireInvitationForEmail(Long id, String email) {
        return invitationRepository.findByIdAndInviteeEmailIgnoreCase(id, email).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.FORBIDDEN, "Lời mời không thuộc tài khoản này"));
    }

    private void requirePending(MemberInvitation i) {
        if (i.getStatus() != InvitationStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lời mời đã được xử lý");
        }

        if (!i.getExpiresAt().isAfter(LocalDateTime.now())) {
            i.setStatus(InvitationStatus.EXPIRED);
            invitationRepository.save(i);
            throw new ResponseStatusException(HttpStatus.GONE, "Lời mời đã hết hạn");
        }
    }

    private void expireOldInvitations(List<MemberInvitation> list) {
        list.stream().filter(i -> i.getStatus() == InvitationStatus.PENDING && !i.getExpiresAt().isAfter(LocalDateTime.now()))
                .forEach(i -> i.setStatus(InvitationStatus.EXPIRED));
    }

    private String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}