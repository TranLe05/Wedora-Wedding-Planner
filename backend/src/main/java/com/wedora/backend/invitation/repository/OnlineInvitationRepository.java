package com.wedora.backend.invitation.repository;

import com.wedora.backend.invitation.entity.OnlineInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OnlineInvitationRepository extends JpaRepository<OnlineInvitation, Long> {
    Optional<OnlineInvitation> findByWeddingId(Long weddingId);

    Optional<OnlineInvitation> findByPublicSlug(String publicSlug);
}