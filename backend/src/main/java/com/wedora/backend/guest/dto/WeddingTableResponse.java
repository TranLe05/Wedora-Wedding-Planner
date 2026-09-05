package com.wedora.backend.guest.dto;

public record WeddingTableResponse(
        Long id,
        String name,
        Integer capacity,
        Double positionX,
        Double positionY,
        Long version
) {

}