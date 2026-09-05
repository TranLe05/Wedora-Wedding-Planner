package com.wedora.backend.guest.repository;

import com.wedora.backend.guest.entity.WeddingTable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WeddingTableRepository extends JpaRepository<WeddingTable, Long> {
    List<WeddingTable> findAllByWeddingId(Long weddingId);
}