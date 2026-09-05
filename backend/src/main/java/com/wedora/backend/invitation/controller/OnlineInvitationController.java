package com.wedora.backend.invitation.controller;

import com.wedora.backend.auth.security.CustomUserPrincipal;
import com.wedora.backend.invitation.dto.OnlineInvitationResponse;
import com.wedora.backend.invitation.dto.UpdateInvitationRequest;
import com.wedora.backend.invitation.mapper.InvitationMapper;
import com.wedora.backend.invitation.service.OnlineInvitationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class OnlineInvitationController {
    private final OnlineInvitationService invitationService;
    private final InvitationMapper invitationMapper;

    @GetMapping("/api/weddings/{weddingId}/invitation")
    public OnlineInvitationResponse getInvitation(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal) {
        return invitationService.getInvitationByWedding(weddingId, principal.getUserId());
    }

    @PutMapping("/api/weddings/{weddingId}/invitation")
    public OnlineInvitationResponse updateInvitation(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal, @Valid @RequestBody UpdateInvitationRequest request) {
        return invitationMapper.toResponse(invitationService.updateDesignAndInfo(weddingId, principal.getUserId(), request));
    }

    @PostMapping("/api/weddings/{weddingId}/invitation/publish")
    public OnlineInvitationResponse publishInvitation(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal) {
        return invitationService.publish(weddingId, principal.getUserId());
    }

    @PostMapping("/api/weddings/{weddingId}/invitation/unpublish")
    public OnlineInvitationResponse unpublishInvitation(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal) {
        return invitationMapper.toResponse(invitationService.unpublish(weddingId, principal.getUserId()));
    }

    @GetMapping("/api/public/invitation/{slug}")
    public ResponseEntity<OnlineInvitationResponse> getPublicInvitation(@PathVariable String slug) {
        return ResponseEntity.ok(invitationService.getByPublicSlug(slug));
    }

    @PutMapping(value = "/api/weddings/{weddingId}/invitation/cover-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OnlineInvitationResponse updateCoverImage(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestPart("coverImage") MultipartFile coverImage) {
        return invitationService.updateCoverImage(weddingId, principal.getUserId(), coverImage);
    }

    @DeleteMapping("/api/weddings/{weddingId}/invitation/cover-image")
    public OnlineInvitationResponse deleteCoverImage(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal) {
        return invitationService.deleteCoverImage(weddingId, principal.getUserId());
    }
}