package com.team1.deskapi.user.dtos.user;

import com.team1.deskapi.user.domain.enums.RoleEnum;
import com.team1.deskapi.user.domain.enums.UserStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        Set<RoleEnum> roles,
        UserStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
