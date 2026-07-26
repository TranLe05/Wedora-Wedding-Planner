package com.wedora.backend.repository;

import com.wedora.backend.entity.Wedding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeddingRepository extends JpaRepository<Wedding, Long> {
    List<Wedding> findAllByCreatedById(Long userId);
}
