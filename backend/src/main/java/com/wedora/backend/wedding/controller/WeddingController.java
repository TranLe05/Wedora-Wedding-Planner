package com.wedora.backend.wedding.controller;

import com.wedora.backend.auth.security.CustomUserPrincipal;
import com.wedora.backend.wedding.dto.CreateWeddingRequest;
import com.wedora.backend.wedding.dto.UpdateWeddingRequest;
import com.wedora.backend.wedding.dto.WeddingResponse;
import com.wedora.backend.wedding.dto.WeddingDashboardResponse;
import com.wedora.backend.wedding.service.IWeddingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/weddings")
@RequiredArgsConstructor
public class WeddingController {
    private final IWeddingService weddingService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WeddingResponse> createWedding(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody CreateWeddingRequest request
    ) {
        WeddingResponse response = weddingService.createWedding(principal.getUserId(), request, null);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<WeddingResponse> createWeddingWithCoupleAvatar(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestPart("request") CreateWeddingRequest request,
            @RequestPart(value = "coupleAvatar", required = false) MultipartFile coupleAvatar
    ) {
        WeddingResponse response = weddingService.createWedding(principal.getUserId(), request, coupleAvatar);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<WeddingResponse> getMyWeddings(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return weddingService.getMyWeddings(principal.getUserId());
    }

    @GetMapping("/{weddingId}")
    public WeddingResponse getWedding(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return weddingService.getWeddingById(weddingId, principal.getUserId());
    }

    @GetMapping("/{weddingId}/dashboard")
    public WeddingDashboardResponse getDashboard(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return weddingService.getDashboard(weddingId, principal.getUserId());
    }

    @PutMapping("/{weddingId}")
    public WeddingResponse updateWedding(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody UpdateWeddingRequest request
    ) {
        return weddingService.updateWedding(weddingId, principal.getUserId(), request);
    }

    @PutMapping(value = "/{weddingId}/couple-avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public WeddingResponse updateCoupleAvatar(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestPart("coupleAvatar") MultipartFile coupleAvatar
    ) {
        return weddingService.updateCoupleAvatar(weddingId, principal.getUserId(), coupleAvatar);
    }

    @DeleteMapping("/{weddingId}/couple-avatar")
    public WeddingResponse deleteCoupleAvatar(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return weddingService.deleteCoupleAvatar(weddingId, principal.getUserId());
    }

    @DeleteMapping("/{weddingId}")
    public ResponseEntity<Void> deleteWedding(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        weddingService.deleteWedding(weddingId, principal.getUserId());

        return ResponseEntity.noContent().build();
    }
}