package org.example.badminton.dto.group;

import java.time.Instant;

public record GroupResponse(
        Long id,
        String name,
        String description,
        String joinCode,
        Long createdByUserId,
        Instant createdAt
) {}