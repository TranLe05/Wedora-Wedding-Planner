package com.wedora.backend.guest.controller;

import com.wedora.backend.auth.security.CustomUserPrincipal;
import com.wedora.backend.guest.dto.*;
import com.wedora.backend.guest.service.GuestExcelService;
import com.wedora.backend.guest.service.GuestManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/weddings/{weddingId}")
@RequiredArgsConstructor
public class GuestController {
    private final GuestManagementService guestService;
    private final GuestExcelService excelService;

    @GetMapping("/guest-groups")
    public List<GuestGroupResponse> getGuestGroups(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal) {
        return guestService.getGuestGroups(weddingId, principal.getUserId());
    }

    @PostMapping("/guest-groups")
    public ResponseEntity<GuestGroupResponse> createGuestGroup(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody GuestGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(guestService.createGuestGroup(weddingId, principal.getUserId(), request));
    }

    @GetMapping("/guests")
    public List<GuestResponse> getGuests(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal) {
        return guestService.getGuests(weddingId, principal.getUserId());
    }

    @PostMapping("/guests")
    public GuestResponse createGuest(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal, @Valid @RequestBody GuestRequest request) {
        return guestService.createGuest(weddingId, principal.getUserId(), request);
    }

    @PutMapping("/guests/{guestId}")
    public GuestResponse updateGuest(@PathVariable Long weddingId, @PathVariable Long guestId, @AuthenticationPrincipal CustomUserPrincipal principal, @Valid @RequestBody GuestRequest request) {
        return guestService.updateGuest(weddingId, guestId, principal.getUserId(), request);
    }

    @DeleteMapping("/guests/{guestId}")
    public ResponseEntity<Void> deleteGuest(@PathVariable Long weddingId, @PathVariable Long guestId, @RequestParam Long version, @AuthenticationPrincipal CustomUserPrincipal principal) {
        guestService.deleteGuest(weddingId, guestId, principal.getUserId(), version);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tables")
    public List<WeddingTableResponse> getTables(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal) {
        return guestService.getTables(weddingId, principal.getUserId());
    }

    @PostMapping("/tables")
    public ResponseEntity<WeddingTableResponse> createTable(@PathVariable Long weddingId, @RequestBody Map<String, String> body, @AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(guestService.createTable(weddingId, principal.getUserId(), body.get("name")));
    }

    @PutMapping("/tables/{tableId}")
    public WeddingTableResponse updateTable(@PathVariable Long weddingId, @PathVariable Long tableId, @AuthenticationPrincipal CustomUserPrincipal principal, @Valid @RequestBody UpdateTableRequest request) {
        return guestService.updateTable(weddingId, tableId, principal.getUserId(), request);
    }

    @DeleteMapping("/tables/{tableId}")
    public ResponseEntity<Void> deleteTable(@PathVariable Long weddingId, @PathVariable Long tableId, @RequestParam Long version, @AuthenticationPrincipal CustomUserPrincipal principal) {
        guestService.deleteTable(weddingId, tableId, principal.getUserId(), version);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/tables/generate")
    public ResponseEntity<Void> generateTables(@PathVariable Long weddingId, @RequestParam int count, @AuthenticationPrincipal CustomUserPrincipal principal) {
        guestService.generateTables(weddingId, principal.getUserId(), count);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/tables/layout")
    public ResponseEntity<Void> updateTableLayout(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal, @Valid @RequestBody List<TablePositionRequest> requests) {
        guestService.updateTableLayouts(weddingId, principal.getUserId(), requests);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/guests/template")
    public ResponseEntity<byte[]> downloadTemplate() throws IOException {
        byte[] data = excelService.generateTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=guest_template.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @PostMapping(value = "/guests/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> importGuests(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal, @RequestPart("file") MultipartFile file) throws IOException {
        guestService.importGuestsFromExcel(weddingId, principal.getUserId(), file);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/guests/export")
    public ResponseEntity<byte[]> exportGuests(@PathVariable Long weddingId, @AuthenticationPrincipal CustomUserPrincipal principal) throws IOException {
        byte[] data = guestService.exportGuests(weddingId, principal.getUserId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=guests.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}