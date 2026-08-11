package com.wedora.backend.wedding.service;

import com.wedora.backend.membership.entity.MemberRole;
import com.wedora.backend.membership.entity.WeddingMember;
import com.wedora.backend.membership.repository.WeddingMemberRepository;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.wedding.repository.WeddingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WeddingAccessService {
    private final WeddingRepository weddingRepository;
    private final WeddingMemberRepository weddingMemberRepository;

    public Wedding getWeddingEntityById(Long weddingId) {
        requireWeddingId(weddingId);

        return weddingRepository.findById(weddingId).orElseThrow(() -> new ResourceNotFoundException("Kế hoạch cưới", weddingId));
    }

    public WeddingMember requireMember(Long weddingId, Long currentUserId) {
        requireWeddingId(weddingId);
        requireAuthenticatedUser(currentUserId);

        return weddingMemberRepository
                .findByWeddingIdAndUserId(weddingId, currentUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền truy cập kế hoạch cưới này"));
    }

    public WeddingMember requireEditor(Long weddingId, Long currentUserId) {
        WeddingMember membership = requireMember(weddingId, currentUserId);
        MemberRole role = membership.getRole();

        if (role != MemberRole.OWNER && role != MemberRole.PARTNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chỉ OWNER hoặc PARTNER được thực hiện thao tác này");
        }

        return membership;
    }

    public WeddingMember requireOwner(Long weddingId, Long currentUserId) {
        WeddingMember membership = requireMember(weddingId, currentUserId);

        if (membership.getRole() != MemberRole.OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chỉ OWNER được thực hiện thao tác này");
        }

        return membership;
    }

    public void requireAuthenticatedUser(Long currentUserId) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Người dùng chưa đăng nhập");
        }
    }

    private void requireWeddingId(Long weddingId) {
        if (weddingId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wedding id không được để trống");
        }
    }
}
