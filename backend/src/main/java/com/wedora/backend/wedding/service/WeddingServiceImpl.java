package com.wedora.backend.wedding.service;

import com.wedora.backend.shared.storage.ImageUploadResult;
import com.wedora.backend.wedding.dto.CreateWeddingRequest;
import com.wedora.backend.wedding.dto.UpdateWeddingRequest;
import com.wedora.backend.wedding.dto.WeddingResponse;
import com.wedora.backend.wedding.dto.WeddingDashboardResponse;
import com.wedora.backend.checklist.entity.TaskStatus;
import com.wedora.backend.checklist.repository.TaskRepository;
import com.wedora.backend.budget.repository.BudgetItemRepository;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.user.entity.User;
import com.wedora.backend.membership.entity.MemberRole;
import com.wedora.backend.membership.entity.WeddingMember;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.wedding.mapper.WeddingMapper;
import com.wedora.backend.user.repository.UserRepository;
import com.wedora.backend.membership.repository.WeddingMemberRepository;
import com.wedora.backend.wedding.repository.WeddingRepository;
import com.wedora.backend.shared.storage.CloudinaryImageService;
import com.wedora.backend.shared.storage.ImageStorageSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WeddingServiceImpl implements IWeddingService {
    private final WeddingRepository weddingRepository;
    private final WeddingMemberRepository weddingMemberRepository;
    private final UserRepository userRepository;
    private final WeddingMapper weddingMapper;
    private final CloudinaryImageService cloudinaryImageService;
    private final ImageStorageSupport imageStorageSupport;
    private final WeddingAccessService weddingAccessService;
    private final TaskRepository taskRepository;
    private final BudgetItemRepository budgetItemRepository;

    @Override
    @Transactional
    public WeddingResponse createWedding(Long currentUserId, CreateWeddingRequest request, MultipartFile coupleAvatar) {
        if (coupleAvatar != null) {
            imageStorageSupport.validateImage(coupleAvatar);
        }

        User currentUser = getUserById(currentUserId);
        Wedding wedding = weddingMapper.toEntity(request);

        wedding.setCreatedBy(currentUser);

        Wedding savedWedding = weddingRepository.saveAndFlush(wedding);
        ImageUploadResult uploadedImage = null;

        try {
            if (coupleAvatar != null) {
                uploadedImage = cloudinaryImageService.upload(
                        coupleAvatar,
                        buildCoupleAvatarFolder(savedWedding.getId())
                );

                savedWedding.setCoupleAvatarUrl(uploadedImage.url());
                savedWedding.setCoupleAvatarPublicId(uploadedImage.publicId());
            }

            WeddingMember ownerMember = new WeddingMember();
            ownerMember.setWedding(savedWedding);
            ownerMember.setUser(currentUser);
            ownerMember.setRole(MemberRole.OWNER);

            weddingMemberRepository.saveAndFlush(ownerMember);
            Wedding completedWedding = weddingRepository.saveAndFlush(savedWedding);

            return weddingMapper.toResponse(completedWedding, MemberRole.OWNER);
        } catch (RuntimeException exception) {
            if (uploadedImage != null) {
                imageStorageSupport.deleteImageSafely(uploadedImage.publicId());
            }

            throw exception;
        }
    }

    @Override
    public List<WeddingResponse> getMyWeddings(Long currentUserId) {
        weddingAccessService.requireAuthenticatedUser(currentUserId);

        List<WeddingMember> memberships = weddingMemberRepository.findAllByUserIdOrderByWeddingUpdatedAtDesc(currentUserId);

        List<WeddingMapper.WeddingWithRole> weddings = memberships.stream()
                .map(member -> new WeddingMapper.WeddingWithRole(member.getWedding(), member.getRole()))
                .toList();

        return weddingMapper.toResponseList(weddings);
    }

    @Override
    public WeddingResponse getWeddingById(Long weddingId, Long currentUserId) {
        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);
        WeddingMember membership = weddingAccessService.requireMember(weddingId, currentUserId);

        return weddingMapper.toResponse(wedding, membership.getRole());
    }

    @Override
    public WeddingDashboardResponse getDashboard(Long weddingId, Long currentUserId) {
        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);
        WeddingMember membership = weddingAccessService.requireMember(weddingId, currentUserId);
        long totalTasks = taskRepository.countByWeddingId(weddingId);
        long completedTasks = taskRepository.countByWeddingIdAndStatus(weddingId, TaskStatus.DONE);
        long canceledTasks = taskRepository.countByWeddingIdAndStatus(weddingId, TaskStatus.CANCELED);
        long activeTasks = totalTasks - canceledTasks;
        int progress = activeTasks == 0 ? 0 : (int) Math.round(completedTasks * 100.0 / activeTasks);
        long days = Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), wedding.getWeddingDate()));
        BigDecimal totalBudget = wedding.getTotalBudget() == null ? BigDecimal.ZERO : wedding.getTotalBudget();

        return new WeddingDashboardResponse(
                weddingId,
                wedding.getVersion(),
                wedding.getWeddingName(),
                wedding.getWeddingDate(),
                days,
                membership.getRole(),
                weddingMemberRepository.countByWeddingId(weddingId),
                totalTasks,
                completedTasks,
                progress,
                totalBudget,
                wedding.getGuestCountEst(),
                wedding.getCoupleAvatarUrl()
        );
    }


    @Override
    @Transactional
    public WeddingResponse updateWedding(Long weddingId, Long currentUserId, UpdateWeddingRequest request) {
        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);
        WeddingMember membership = weddingAccessService.requireEditor(weddingId, currentUserId);

        requireCurrentVersion(wedding, request.version());
        weddingMapper.updateEntity(request, wedding);

        Wedding savedWedding = weddingRepository.save(wedding);

        return weddingMapper.toResponse(savedWedding, membership.getRole());
    }

    @Override
    @Transactional
    public WeddingResponse updateCoupleAvatar(Long weddingId, Long currentUserId, MultipartFile coupleAvatar) {
        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);
        WeddingMember membership = weddingAccessService.requireEditor(weddingId, currentUserId);

        imageStorageSupport.validateImage(coupleAvatar);

        String oldPublicId = wedding.getCoupleAvatarPublicId();
        ImageUploadResult uploadedImage = cloudinaryImageService.upload(coupleAvatar, buildCoupleAvatarFolder(weddingId));

        WeddingResponse response;

        try {
            wedding.setCoupleAvatarUrl(uploadedImage.url());
            wedding.setCoupleAvatarPublicId(uploadedImage.publicId());

            Wedding savedWedding = weddingRepository.saveAndFlush(wedding);

            response = weddingMapper.toResponse(savedWedding, membership.getRole());
        } catch (RuntimeException exception) {
            imageStorageSupport.deleteImageSafely(uploadedImage.publicId());
            throw exception;
        }

        imageStorageSupport.deleteOldImageSafely(oldPublicId, uploadedImage.publicId());

        return response;
    }

    @Override
    @Transactional
    public WeddingResponse deleteCoupleAvatar(Long weddingId, Long currentUserId) {
        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);
        WeddingMember membership = weddingAccessService.requireEditor(weddingId, currentUserId);

        String oldAvatarUrl = wedding.getCoupleAvatarUrl();
        String oldPublicId = wedding.getCoupleAvatarPublicId();

        if ((oldAvatarUrl == null || oldAvatarUrl.isBlank()) && (oldPublicId == null || oldPublicId.isBlank())) {
            return weddingMapper.toResponse(wedding, membership.getRole());
        }

        wedding.setCoupleAvatarUrl(null);
        wedding.setCoupleAvatarPublicId(null);

        Wedding savedWedding = weddingRepository.saveAndFlush(wedding);

        imageStorageSupport.deleteImageSafely(oldPublicId);

        return weddingMapper.toResponse(savedWedding, membership.getRole());
    }

    @Override
    @Transactional
    public void deleteWedding(Long weddingId, Long currentUserId) {
        weddingAccessService.requireOwner(weddingId, currentUserId);

        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);

        String coupleAvatarPublicId = wedding.getCoupleAvatarPublicId();

        weddingRepository.delete(wedding);
        weddingRepository.flush();

        imageStorageSupport.deleteImageSafely(coupleAvatarPublicId);
    }

    private void requireCurrentVersion(Wedding wedding, Long requestedVersion) {
        if (requestedVersion == null || !requestedVersion.equals(wedding.getVersion())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Kế hoạch cưới vừa được thành viên khác cập nhật. Vui lòng tải lại dữ liệu"
            );
        }
    }

    private User getUserById(Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Người dùng chưa đăng nhập");
        }

        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Người dùng", userId));
    }

    private String buildCoupleAvatarFolder(Long weddingId) {
        return "wedding-planner/weddings/" + weddingId + "/couple-avatar";
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}