package com.team1.deskapi.user.dtos.role;

import com.team1.deskapi.user.domain.enums.RoleEnum;

import java.util.UUID;

public record RoleResponse(
        UUID id,
        RoleEnum name,
        String description
) {
}
