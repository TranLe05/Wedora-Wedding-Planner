package com.wedora.backend.guest.dto;

import jakarta.validation.constraints.NotNull;

public record TablePositionRequest(
        @NotNull
        Long id,

        @NotNull
        Double positionX,

        @NotNull
        Double positionY,

        @NotNull
        Long version
) {}