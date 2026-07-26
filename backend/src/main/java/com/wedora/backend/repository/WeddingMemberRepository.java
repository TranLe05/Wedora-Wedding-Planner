package com.wedora.backend.repository;

import com.wedora.backend.entity.membership.MemberRole;
import com.wedora.backend.entity.membership.WeddingMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WeddingMemberRepository extends JpaRepository<WeddingMember, Long> {
    boolean existsByWeddingIdAndUserId(Long weddingId, Long userId);

    Optional<WeddingMember> findByWeddingIdAndUserId(Long weddingId, Long userId);

    long countByWeddingIdAndRole(Long weddingId, MemberRole role);
}
