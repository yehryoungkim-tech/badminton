package org.example.badminton.dto.group;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GroupCreateRequest(
        @NotBlank String name,
        String description,
        @NotBlank String joinCode,
        @NotNull Long createdByUserId
) {}