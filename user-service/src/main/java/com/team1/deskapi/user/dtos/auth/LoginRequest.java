package com.team1.deskapi.user.dtos.auth;

import com.team1.deskapi.user.validation.MaxUtf8Bytes;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @Email(message = "Incorrect email format")
        @NotBlank(message = "Email is required")
        @Size(max = 255, message = "Email cannot exceed 255 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(max = 72, message = "Password cannot exceed 72 characters")
        @MaxUtf8Bytes(72)
        String password
) {
}
