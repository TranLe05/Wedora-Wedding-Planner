package com.wedora.backend.invitation.service;

import com.wedora.backend.invitation.dto.OnlineInvitationResponse;
import com.wedora.backend.invitation.dto.UpdateInvitationRequest;
import com.wedora.backend.invitation.entity.OnlineInvitation;
import com.wedora.backend.invitation.entity.OnlineInvitationStatus;
import com.wedora.backend.invitation.mapper.InvitationMapper;
import com.wedora.backend.invitation.repository.OnlineInvitationRepository;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.shared.storage.CloudinaryImageService;
import com.wedora.backend.shared.storage.ImageStorageSupport;
import com.wedora.backend.shared.storage.ImageUploadResult;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.wedding.service.WeddingAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OnlineInvitationService {
    private final OnlineInvitationRepository invitationRepository;
    private final WeddingAccessService accessService;
    private final InvitationMapper invitationMapper;
    private final CloudinaryImageService cloudinaryImageService;
    private final ImageStorageSupport imageStorageSupport;

    @Transactional
    public OnlineInvitation getOrCreateDraft(Long weddingId, Long userId) {
        accessService.requireEditor(weddingId, userId);
        Wedding wedding = accessService.getWeddingEntityById(weddingId);

        return invitationRepository.findByWeddingId(weddingId)
                .map(existing -> backfillFromWedding(existing, wedding))
                .orElseGet(() -> createDraft(wedding));
    }

    private OnlineInvitation createDraft(Wedding wedding) {
        OnlineInvitation draft = new OnlineInvitation();
        draft.setWedding(wedding);
        draft.setTemplateKey("TEMPLATE_01");
        draft.setTitle(wedding.getWeddingName());
        draft.setMessage("Trân trọng kính mời...");
        draft.setPublicSlug(UUID.randomUUID().toString());
        draft.setDate(wedding.getWeddingDate());
        draft.setTime(wedding.getWeddingTime());
        draft.setLocation(wedding.getLocation());
        draft.setCoverImageUrl(wedding.getCoupleAvatarUrl());
        draft.setCustomData("{}");
        draft.setStatus(OnlineInvitationStatus.DRAFT);
        return invitationRepository.save(draft);
    }

    private OnlineInvitation backfillFromWedding(OnlineInvitation invitation, Wedding wedding) {
        if (invitation.getStatus() != OnlineInvitationStatus.DRAFT) {
            return invitation;
        }

        boolean changed = false;

        if (isBlank(invitation.getTitle())) {
            invitation.setTitle(wedding.getWeddingName());
            changed = true;
        }
        if (invitation.getDate() == null) {
            invitation.setDate(wedding.getWeddingDate());
            changed = true;
        }
        if (invitation.getTime() == null) {
            invitation.setTime(wedding.getWeddingTime());
            changed = true;
        }
        if (isBlank(invitation.getLocation())) {
            invitation.setLocation(wedding.getLocation());
            changed = true;
        }
        if (isBlank(invitation.getCoverImageUrl()) && isBlank(invitation.getCoverImagePublicId())) {
            invitation.setCoverImageUrl(wedding.getCoupleAvatarUrl());
            changed = true;
        }

        return changed ? invitationRepository.save(invitation) : invitation;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    @Transactional
    public OnlineInvitation updateDesignAndInfo(Long weddingId, Long userId, UpdateInvitationRequest req) {
        OnlineInvitation invitation = getOrCreateDraft(weddingId, userId);

        invitation.setTitle(req.title());
        invitation.setMessage(req.message());
        invitation.setDate(req.displayDate());
        invitation.setTime(req.displayTime());
        invitation.setLocation(req.displayLocation());
        invitation.setTemplateKey(req.templateKey());
        invitation.setCustomData(req.customData() != null ? req.customData() : "{}");

        return invitationRepository.save(invitation);
    }

    @Transactional
    public OnlineInvitationResponse updateCoverImage(Long weddingId, Long userId, MultipartFile file) {
        accessService.requireEditor(weddingId, userId);
        OnlineInvitation inv = getOrCreateDraft(weddingId, userId);
        imageStorageSupport.validateImage(file);

        String oldPublicId = inv.getCoverImagePublicId();
        ImageUploadResult upload = cloudinaryImageService.upload(file, "wedding-planner/invitations/" + inv.getId() + "/cover");

        try {
            inv.setCoverImageUrl(upload.url());
            inv.setCoverImagePublicId(upload.publicId());
            inv = invitationRepository.saveAndFlush(inv);
        } catch (RuntimeException e) {
            imageStorageSupport.deleteImageSafely(upload.publicId());
            throw e;
        }

        imageStorageSupport.deleteOldImageSafely(oldPublicId, upload.publicId());
        return invitationMapper.toResponse(inv);
    }

    @Transactional
    public OnlineInvitationResponse deleteCoverImage(Long weddingId, Long userId) {
        accessService.requireEditor(weddingId, userId);
        OnlineInvitation inv = getOrCreateDraft(weddingId, userId);

        String oldPublicId = inv.getCoverImagePublicId();
        if (oldPublicId == null || oldPublicId.isBlank()) {
            return invitationMapper.toResponse(inv);
        }

        inv.setCoverImageUrl(null);
        inv.setCoverImagePublicId(null);
        inv = invitationRepository.saveAndFlush(inv);

        imageStorageSupport.deleteImageSafely(oldPublicId);
        return invitationMapper.toResponse(inv);
    }

    @Transactional
    public OnlineInvitationResponse getInvitationByWedding(Long weddingId, Long userId) {
        com.wedora.backend.membership.entity.WeddingMember member = accessService.requireMember(weddingId, userId);

        if (member.getRole() == com.wedora.backend.membership.entity.MemberRole.VIEWER) {
            return invitationRepository.findByWeddingId(weddingId)
                    .map(invitationMapper::toResponse)
                    .orElseGet(() -> {
                        Wedding wedding = member.getWedding();
                        return new OnlineInvitationResponse(
                                null, wedding.getWeddingName(), "Trân trọng kính mời...",
                                wedding.getWeddingDate(), wedding.getWeddingTime(), wedding.getLocation(),
                                "TEMPLATE_01", "{}", wedding.getCoupleAvatarUrl(), null,
                                OnlineInvitationStatus.DRAFT, 0L
                        );
                    });
        }

        return invitationMapper.toResponse(getOrCreateDraft(weddingId, userId));
    }

    @Transactional
    public OnlineInvitationResponse publish(Long weddingId, Long userId) {
        OnlineInvitation invitation = getOrCreateDraft(weddingId, userId);
        invitation.setStatus(OnlineInvitationStatus.PUBLISHED);
        invitation.setPublishedAt(java.time.LocalDateTime.now());
        return invitationMapper.toResponse(invitationRepository.save(invitation));
    }

    @Transactional
    public OnlineInvitationResponse getByPublicSlug(String slug) {
        OnlineInvitation inv = invitationRepository.findByPublicSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Thiệp cưới", slug));
        if (inv.getStatus() != OnlineInvitationStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Thiệp chưa được công bố");
        }
        return invitationMapper.toResponse(inv);
    }

    @Transactional
    public OnlineInvitation unpublish(Long weddingId, Long userId) {
        OnlineInvitation invitation = getOrCreateDraft(weddingId, userId);
        invitation.setStatus(OnlineInvitationStatus.UNPUBLISHED);
        return invitationRepository.save(invitation);
    }
}