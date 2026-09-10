package com.wedora.backend.guest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GuestGroupRequest(
        @NotBlank(message = "Tên nhóm không được để trống nhé")
        @Size(max = 100, message = "Tên nhóm không được vượt quá 100 ký tự nhé")
        String name,

        @Size(max = 1000, message = "Mô tả không được vượt quá 1000 ký tự nhé")
        String description
) {

}