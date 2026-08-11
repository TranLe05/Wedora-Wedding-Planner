package com.wedora.backend.membership.repository;

import com.wedora.backend.membership.entity.MemberRole;
import com.wedora.backend.membership.entity.WeddingMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WeddingMemberRepository extends JpaRepository<WeddingMember, Long> {
    boolean existsByWeddingIdAndUserId(Long weddingId, Long userId);

    Optional<WeddingMember> findByWeddingIdAndUserId(Long weddingId, Long userId);

    long countByWeddingIdAndRole(Long weddingId, MemberRole role);

    List<WeddingMember> findAllByUserIdOrderByWeddingUpdatedAtDesc(Long userId);

    List<WeddingMember> findAllByWeddingIdOrderByJoinedAtAsc(Long weddingId);

    long countByWeddingId(Long weddingId);
}
