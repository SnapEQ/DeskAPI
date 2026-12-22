package com.team1.deskapi.user.dtos.user;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PartialUpdateUserRequest(
        @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "First name must not be blank")
        String firstName,

        @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Last name must not be blank")
        String lastName
) {
}
