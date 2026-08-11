package com.wedora.backend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email không được để trống nhé")
        @Email(message = "Email phải đúng định dạng nhé")
        String email,

        @NotBlank(message = "Mật khẩu không được để trống nhé")
        String password
) {
}