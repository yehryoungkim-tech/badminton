package org.example.badminton.dto.membership;

import jakarta.validation.constraints.NotNull;

public record JoinRequest(
        @NotNull Long groupId,
        @NotNull Long userId
) {}