package com.wedora.backend.guest.repository;

import com.wedora.backend.guest.entity.GuestGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GuestGroupRepository extends JpaRepository<GuestGroup, Long> {
    Optional<GuestGroup> findByWeddingIdAndName(Long weddingId, String name);

    List<GuestGroup> findAllByWeddingIdOrderByNameAsc(Long weddingId);
}