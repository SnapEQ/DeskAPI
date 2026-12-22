package com.team1.deskapi.user.dtos.auth;

import com.team1.deskapi.user.validation.MaxUtf8Bytes;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Email(message = "Incorrect email format")
        @NotBlank(message = "Email is required")
        @Size(min = 6, max = 255, message = "Email must be between 6 and 255 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 16, max = 72, message = "Password must be between 16 and 72 characters")
        @MaxUtf8Bytes(72)
        String password,

        @NotBlank(message = "First name is required")
        @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
        String lastName
) {
}
