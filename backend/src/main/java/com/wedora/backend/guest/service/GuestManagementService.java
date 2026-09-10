package com.wedora.backend.guest.service;

import com.wedora.backend.guest.dto.*;
import com.wedora.backend.guest.entity.*;
import com.wedora.backend.guest.mapper.GuestMapper;
import com.wedora.backend.guest.repository.*;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.wedding.service.WeddingAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GuestManagementService {
    private final GuestRepository guestRepository;
    private final GuestGroupRepository groupRepository;
    private final WeddingTableRepository tableRepository;
    private final GuestExcelService excelService;
    private final WeddingAccessService accessService;
    private final GuestMapper guestMapper;

    public List<GuestResponse> getGuests(Long weddingId, Long userId) {
        accessService.requireMember(weddingId, userId);
        return guestRepository.findAllByWeddingId(weddingId).stream().map(guestMapper::toResponse).toList();
    }

    public List<GuestGroupResponse> getGuestGroups(Long weddingId, Long userId) {
        accessService.requireMember(weddingId, userId);
        return groupRepository.findAllByWeddingIdOrderByNameAsc(weddingId).stream()
                .map(group -> new GuestGroupResponse(group.getId(), group.getName(), group.getDescription(), group.getVersion()))
                .toList();
    }

    @Transactional
    public GuestGroupResponse createGuestGroup(Long weddingId, Long userId, GuestGroupRequest request) {
        accessService.requireEditor(weddingId, userId);
        Wedding wedding = accessService.getWeddingEntityById(weddingId);
        String name = request.name().trim().replaceAll("\\s+", " ");

        if (groupRepository.findByWeddingIdAndName(weddingId, name).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nhóm khách mời đã tồn tại");
        }

        GuestGroup group = new GuestGroup();
        group.setWedding(wedding);
        group.setName(name);
        group.setDescription(request.description() == null || request.description().isBlank()
                ? null : request.description().trim());

        GuestGroup saved = groupRepository.saveAndFlush(group);
        return new GuestGroupResponse(saved.getId(), saved.getName(), saved.getDescription(), saved.getVersion());
    }

    public List<WeddingTableResponse> getTables(Long weddingId, Long userId) {
        accessService.requireMember(weddingId, userId);
        return tableRepository.findAllByWeddingId(weddingId).stream().map(guestMapper::toTableResponse).toList();
    }

    @Transactional
    public GuestResponse createGuest(Long weddingId, Long userId, GuestRequest request) {
        accessService.requireEditor(weddingId, userId);

        Wedding wedding = accessService.getWeddingEntityById(weddingId);
        Guest guest = new Guest();

        guest.setWedding(wedding);
        applyGuestData(guest, request.fullName(), request.phone(), request.side(), request.note(), request.isInvitationSent(), request.groupId(), request.tableId(), wedding);

        return guestMapper.toResponse(guestRepository.saveAndFlush(guest));
    }

    @Transactional
    public GuestResponse updateGuest(Long weddingId, Long guestId, Long userId, GuestRequest request) {
        accessService.requireEditor(weddingId, userId);

        Guest guest = requireGuest(weddingId, guestId);

        requireVersion(guest.getVersion(), request.version());
        applyGuestData(guest, request.fullName(), request.phone(), request.side(), request.note(), request.isInvitationSent(), request.groupId(), request.tableId(), guest.getWedding());

        return guestMapper.toResponse(guestRepository.saveAndFlush(guest));
    }

    @Transactional
    public void deleteGuest(Long weddingId, Long guestId, Long userId, Long version) {
        accessService.requireEditor(weddingId, userId);
        Guest guest = requireGuest(weddingId, guestId);
        requireVersion(guest.getVersion(), version);
        guestRepository.delete(guest);
    }

    @Transactional
    public WeddingTableResponse createTable(Long weddingId, Long userId, String tableName) {
        accessService.requireEditor(weddingId, userId);
        Wedding wedding = accessService.getWeddingEntityById(weddingId);
        WeddingTable table = new WeddingTable();
        table.setWedding(wedding);
        table.setName(tableName);
        return guestMapper.toTableResponse(tableRepository.saveAndFlush(table));
    }

    @Transactional
    public WeddingTableResponse updateTable(Long weddingId, Long tableId, Long userId, UpdateTableRequest request) {
        accessService.requireEditor(weddingId, userId);
        WeddingTable table = tableRepository.findById(tableId)
                .filter(t -> t.getWedding().getId().equals(weddingId))
                .orElseThrow(() -> new ResourceNotFoundException("Bàn tiệc", tableId));
        requireVersion(table.getVersion(), request.version());
        table.setName(request.name());
        table.setCapacity(request.capacity());
        return guestMapper.toTableResponse(tableRepository.saveAndFlush(table));
    }

    @Transactional
    public void deleteTable(Long weddingId, Long tableId, Long userId, Long version) {
        accessService.requireEditor(weddingId, userId);
        WeddingTable table = tableRepository.findById(tableId)
                .filter(t -> t.getWedding().getId().equals(weddingId))
                .orElseThrow(() -> new ResourceNotFoundException("Bàn tiệc", tableId));
        requireVersion(table.getVersion(), version);

        List<Guest> guestsAtTable = guestRepository.findAllByWeddingId(weddingId).stream()
                .filter(g -> g.getTable() != null && g.getTable().getId().equals(tableId)).toList();
        for (Guest g : guestsAtTable) {
            g.setTable(null);
            guestRepository.save(g);
        }

        tableRepository.delete(table);
    }

    @Transactional
    public void generateTables(Long weddingId, Long userId, int targetCount) {
        accessService.requireEditor(weddingId, userId);
        Wedding wedding = accessService.getWeddingEntityById(weddingId);

        List<WeddingTable> currentTables = tableRepository.findAllByWeddingId(weddingId);
        int currentCount = currentTables.size();

        if (targetCount > currentCount) {
            for (int i = 1; i <= (targetCount - currentCount); i++) {
                WeddingTable table = new WeddingTable();
                table.setWedding(wedding);
                table.setName("Bàn " + (currentCount + i));
                tableRepository.save(table);
            }
        } else if (targetCount < currentCount) {
            for (int i = currentCount - 1; i >= targetCount; i--) {
                WeddingTable tableToRemove = currentTables.get(i);

                List<Guest> guestsAtTable = guestRepository.findAllByWeddingId(weddingId).stream()
                        .filter(g -> g.getTable() != null && g.getTable().getId().equals(tableToRemove.getId())).toList();
                for (Guest g : guestsAtTable) {
                    g.setTable(null);
                    guestRepository.save(g);
                }

                tableRepository.delete(tableToRemove);
            }
        }
    }

    @Transactional
    public void updateTableLayouts(Long weddingId, Long userId, List<TablePositionRequest> requests) {
        accessService.requireEditor(weddingId, userId);
        for (TablePositionRequest req : requests) {
            WeddingTable table = tableRepository.findById(req.id())
                    .filter(t -> t.getWedding().getId().equals(weddingId))
                    .orElseThrow(() -> new ResourceNotFoundException("Bàn tiệc", req.id()));
            requireVersion(table.getVersion(), req.version());
            table.setPositionX(req.positionX());
            table.setPositionY(req.positionY());
            tableRepository.save(table);
        }
    }

    @Transactional
    public void importGuestsFromExcel(Long weddingId, Long userId, MultipartFile file) throws IOException {
        accessService.requireEditor(weddingId, userId);
        Wedding wedding = accessService.getWeddingEntityById(weddingId);
        List<GuestImportDTO> parsedGuests = excelService.parseExcelFile(file);

        for (GuestImportDTO dto : parsedGuests) {
            Guest guest = new Guest();
            guest.setWedding(wedding);
            applyGuestDataFromImport(guest, dto.fullName(), dto.phone(), dto.side(), dto.note(), dto.isInvitationSent(), dto.groupName(), null, wedding);
            guestRepository.save(guest);
        }
    }

    public byte[] exportGuests(Long weddingId, Long userId) throws IOException {
        accessService.requireMember(weddingId, userId);
        List<Guest> guests = guestRepository.findAllByWeddingId(weddingId);
        return excelService.exportGuests(guests);
    }

    private void applyGuestData(Guest guest, String fullName, String phone, GuestSide side, String note, boolean isInvitationSent, Long groupId, Long tableId, Wedding wedding) {
        guest.setFullName(fullName.trim());
        guest.setPhone(phone);
        guest.setSide(side != null ? side : GuestSide.COMMON);
        guest.setNote(note);
        guest.setInvitationSent(isInvitationSent);

        if (groupId != null) {
            GuestGroup group = groupRepository.findById(groupId)
                    .filter(g -> g.getWedding().getId().equals(wedding.getId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Nhóm khách mời", groupId));
            guest.setGroup(group);
        } else {
            guest.setGroup(null);
        }

        if (tableId != null) {
            WeddingTable table = tableRepository.findById(tableId)
                    .filter(t -> t.getWedding().getId().equals(wedding.getId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Bàn tiệc", tableId));
            guest.setTable(table);
        } else {
            guest.setTable(null);
        }
    }

    private void applyGuestDataFromImport(Guest guest, String fullName, String phone, GuestSide side, String note, boolean isInvitationSent, String groupName, Long tableId, Wedding wedding) {
        guest.setFullName(fullName.trim());
        guest.setPhone(phone);
        guest.setSide(side != null ? side : GuestSide.COMMON);
        guest.setNote(note);
        guest.setInvitationSent(isInvitationSent);

        if (groupName != null && !groupName.isBlank()) {
            GuestGroup group = groupRepository.findByWeddingIdAndName(wedding.getId(), groupName.trim())
                    .orElseGet(() -> {
                        GuestGroup newGroup = new GuestGroup();
                        newGroup.setWedding(wedding);
                        newGroup.setName(groupName.trim());
                        return groupRepository.save(newGroup);
                    });
            guest.setGroup(group);
        } else {
            guest.setGroup(null);
        }
        guest.setTable(null);
    }

    private Guest requireGuest(Long weddingId, Long guestId) {
        return guestRepository.findById(guestId)
                .filter(g -> g.getWedding().getId().equals(weddingId))
                .orElseThrow(() -> new ResourceNotFoundException("Khách mời", guestId));
    }

    private void requireVersion(Long currentVersion, Long requestedVersion) {
        if (!currentVersion.equals(requestedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Dữ liệu đã cũ, vui lòng tải lại");
        }
    }
}