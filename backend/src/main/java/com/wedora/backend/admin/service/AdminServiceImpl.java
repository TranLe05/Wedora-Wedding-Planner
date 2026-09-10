package com.wedora.backend.admin.service;

import com.wedora.backend.admin.dto.AdminStatsResponse;
import com.wedora.backend.admin.dto.AdminUserResponse;
import com.wedora.backend.admin.dto.AdminWeddingResponse;
import com.wedora.backend.admin.dto.PageResponse;
import com.wedora.backend.admin.mapper.AdminMapper;
import com.wedora.backend.membership.repository.WeddingMemberRepository;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.user.entity.User;
import com.wedora.backend.user.entity.UserStatus;
import com.wedora.backend.user.repository.UserRepository;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.wedding.repository.WeddingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminServiceImpl implements IAdminService {
    private final UserRepository userRepository;
    private final WeddingRepository weddingRepository;
    private final WeddingMemberRepository weddingMemberRepository;
    private final AdminMapper adminMapper;

    @Override
    public AdminStatsResponse getStats() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByStatus(UserStatus.ACTIVE);
        long inactiveUsers = userRepository.countByStatus(UserStatus.INACTIVE);
        long newUsersLast7Days = userRepository.countByCreatedAtAfter(LocalDateTime.now().minusDays(7));
        long totalWeddings = weddingRepository.count();

        return new AdminStatsResponse(totalUsers, activeUsers, inactiveUsers, newUsersLast7Days, totalWeddings);
    }

    @Override
    public PageResponse<AdminUserResponse> getUsers(String search, int page, int size) {
        Pageable pageable = buildPageable(page, size, "createdAt");
        String keyword = search == null ? "" : search.trim();

        Page<User> users = userRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword, pageable);

        return PageResponse.from(users.map(adminMapper::toUserResponse));
    }

    @Override
    @Transactional
    public AdminUserResponse updateUserStatus(Long currentAdminId, Long targetUserId, UserStatus newStatus) {
        if (currentAdminId.equals(targetUserId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bạn không thể tự khóa tài khoản của chính mình");
        }

        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng", targetUserId));

        user.setStatus(newStatus);

        User saved = userRepository.saveAndFlush(user);

        return adminMapper.toUserResponse(saved);
    }

    @Override
    public PageResponse<AdminWeddingResponse> getWeddings(String search, int page, int size) {
        Pageable pageable = buildPageable(page, size, "createdAt");
        String keyword = search == null ? "" : search.trim();

        Page<Wedding> weddings = weddingRepository.findByWeddingNameContainingIgnoreCase(keyword, pageable);

        Page<AdminWeddingResponse> mapped = weddings.map(wedding -> {
            long memberCount = weddingMemberRepository.countByWeddingId(wedding.getId());
            return adminMapper.toWeddingResponse(wedding, memberCount);
        });

        return PageResponse.from(mapped);
    }

    private Pageable buildPageable(int page, int size, String sortField) {
        int safePage = Math.max(page - 1, 0);
        int safeSize = size <= 0 ? 10 : Math.min(size, 100);

        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, sortField));
    }
}