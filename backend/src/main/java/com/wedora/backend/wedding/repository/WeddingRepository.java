package com.wedora.backend.wedding.repository;

import com.wedora.backend.wedding.entity.Wedding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeddingRepository extends JpaRepository<Wedding, Long> {
    List<Wedding> findAllByCreatedById(Long userId);
}
