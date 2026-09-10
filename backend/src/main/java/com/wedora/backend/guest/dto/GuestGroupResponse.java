package com.wedora.backend.guest.dto;

public record GuestGroupResponse(
        Long id,
        String name,
        String description,
        Long version
) {

}