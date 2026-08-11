package com.wedora.backend.membership.controller;

import com.wedora.backend.auth.security.CustomUserPrincipal;
import com.wedora.backend.membership.dto.*;
import com.wedora.backend.membership.service.MembershipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class MembershipController {
    private final MembershipService service;

    @GetMapping("/api/weddings/{weddingId}/members")
    public List<MemberResponse> members(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return service.getMembers(weddingId, principal.getUserId());
    }

    @GetMapping("/api/weddings/{weddingId}/invitations")
    public List<InvitationResponse> invitations(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return service.getWeddingInvitations(weddingId, principal.getUserId());
    }

    @PostMapping("/api/weddings/{weddingId}/invitations")
    public ResponseEntity<InvitationResponse> invite(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody InviteMemberRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.invite(weddingId, principal.getUserId(), request));
    }

    @PatchMapping("/api/weddings/{weddingId}/members/{memberId}/role")
    public MemberResponse role(
            @PathVariable Long weddingId,
            @PathVariable Long memberId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody UpdateMemberRoleRequest request
    ) {
        return service.changeRole(weddingId, memberId, principal.getUserId(), request);
    }

    @DeleteMapping("/api/weddings/{weddingId}/members/{memberId}")
    public ResponseEntity<Void> remove(
            @PathVariable Long weddingId,
            @PathVariable Long memberId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        service.removeMember(weddingId, memberId, principal.getUserId());

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/weddings/{weddingId}/invitations/{invitationId}")
    public ResponseEntity<Void> revoke(
            @PathVariable Long weddingId,
            @PathVariable Long invitationId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        service.revokeInvitation(weddingId, invitationId, principal.getUserId());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/member-invitations")
    public List<InvitationResponse> mine(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return service.getMyInvitations(principal.getEmail());
    }

    @PostMapping("/api/member-invitations/{id}/accept")
    public MemberResponse accept(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return service.accept(id, principal.getUserId(), principal.getEmail());
    }

    @PostMapping("/api/member-invitations/{id}/reject")
    public ResponseEntity<Void> reject(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        service.reject(id, principal.getEmail());

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/member-invitations/by-token/{token}/accept")
    public MemberResponse acceptToken(
            @PathVariable String token,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return service.acceptByToken(token, principal.getUserId(), principal.getEmail());
    }

    @PostMapping("/api/member-invitations/by-token/{token}/reject")
    public ResponseEntity<Void> rejectToken(
            @PathVariable String token,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        service.rejectByToken(token, principal.getEmail());

        return ResponseEntity.noContent().build();
    }
}
