package com.wedora.backend.guest.mapper;

import com.wedora.backend.guest.dto.GuestResponse;
import com.wedora.backend.guest.dto.WeddingTableResponse;
import com.wedora.backend.guest.entity.Guest;
import com.wedora.backend.guest.entity.WeddingTable;
import org.springframework.stereotype.Component;

@Component
public class GuestMapper {
    public GuestResponse toResponse(Guest guest) {
        return new GuestResponse(
                guest.getId(),
                guest.getFullName(),
                guest.getPhone(),
                guest.getSide(),
                guest.getGroup() != null ? guest.getGroup().getId() : null,
                guest.getGroup() != null ? guest.getGroup().getName() : null,
                guest.getTable() != null ? guest.getTable().getId() : null,
                guest.getTable() != null ? guest.getTable().getName() : null,
                guest.getNote(),
                guest.isInvitationSent(),
                guest.getVersion()
        );
    }

    public WeddingTableResponse toTableResponse(WeddingTable table) {
        return new WeddingTableResponse(
                table.getId(),
                table.getName(),
                table.getCapacity(),
                table.getPositionX(),
                table.getPositionY(),
                table.getVersion()
        );
    }
}