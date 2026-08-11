package com.wedora.backend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Họ và tên không được để trống nhé")
        @Size(min = 2, max = 100, message = "Họ và tên phải có ít nhất 2 ký tự và không vượt quá 100 ký tự nhé")
        String fullName,

        @NotBlank(message = "Email không được để trống nhé")
        @Email
        @Size(max = 100, message = "Email không được vượt quá 100 ký tự nhé")
        String email,

        @NotBlank(message = "Mật khẩu không được để trống nhé")
        @Size(min = 8, max = 100, message = "Mật khẩu phải có ít nhất 8 ký tự và không vượt quá 100 ký tự nhé")
        String password,

        @NotBlank(message = "Hãy xác nhận lại mật khẩu nhé")
        String confirmPassword
) {
}