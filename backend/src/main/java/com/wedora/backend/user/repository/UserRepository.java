package com.wedora.backend.user.repository;

import com.wedora.backend.user.entity.User;
import com.wedora.backend.user.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Page<User> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String fullNameKeyword, String emailKeyword, Pageable pageable);

    long countByStatus(UserStatus status);

    long countByCreatedAtAfter(LocalDateTime since);
}
