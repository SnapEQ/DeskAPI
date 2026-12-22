package com.team1.deskapi.user.dtos.auth;

import com.team1.deskapi.user.validation.MaxUtf8Bytes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Old password is required")
        @Size(max = 72, message = "Old password cannot exceed 72 characters")
        @MaxUtf8Bytes(72)
        String oldPassword,

        @NotBlank(message = "New password is required")
        @Size(min = 16, max = 72, message = "New password must be between 16 and 72 characters")
        @MaxUtf8Bytes(72)
        String newPassword
) {
}
