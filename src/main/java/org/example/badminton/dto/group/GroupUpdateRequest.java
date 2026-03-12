package org.example.badminton.dto.group;

public record GroupUpdateRequest(
        String name,
        String description,
        String joinCode
) {}