package com.wedora.backend.membership.repository;

import com.wedora.backend.membership.entity.InvitationStatus;
import com.wedora.backend.membership.entity.MemberInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MemberInvitationRepository extends JpaRepository<MemberInvitation, Long> {
    List<MemberInvitation> findAllByWeddingIdOrderByCreatedAtDesc(Long weddingId);

    List<MemberInvitation> findAllByInviteeEmailIgnoreCaseAndStatusOrderByCreatedAtDesc(String email, InvitationStatus status);

    Optional<MemberInvitation> findByIdAndInviteeEmailIgnoreCase(Long id, String email);

    Optional<MemberInvitation> findByTokenHash(String tokenHash);

    boolean existsByWeddingIdAndInviteeEmailIgnoreCaseAndStatusAndExpiresAtAfter(Long weddingId, String email, InvitationStatus status, LocalDateTime now);

    boolean existsByWeddingIdAndRoleAndStatusAndExpiresAtAfter(Long weddingId, com.wedora.backend.membership.entity.MemberRole role, InvitationStatus status, LocalDateTime now);
}