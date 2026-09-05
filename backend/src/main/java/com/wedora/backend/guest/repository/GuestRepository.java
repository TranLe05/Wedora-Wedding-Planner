package com.wedora.backend.guest.repository;

import com.wedora.backend.guest.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GuestRepository extends JpaRepository<Guest, Long> {
    List<Guest> findAllByWeddingId(Long weddingId);
}