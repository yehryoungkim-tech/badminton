package org.example.badminton.dto.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.badminton.domain.EventType;

import java.time.Instant;

public record EventCreateRequest(
        @NotNull Long groupId,
        @NotNull Long createdByUserId,
        @NotBlank String title,
        @NotNull EventType eventType,
        String location,
        @NotNull Instant startTime,
        @NotNull Instant endTime,
        Integer capacity,
        String notes
) {}