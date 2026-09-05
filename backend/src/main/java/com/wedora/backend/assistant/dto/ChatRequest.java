package com.wedora.backend.assistant.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
        @NotBlank(message = "Tin nhắn không được để trống nhé")
        String message
) {

}