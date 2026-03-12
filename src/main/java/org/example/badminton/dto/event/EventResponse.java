package org.example.badminton.dto.event;

import org.example.badminton.domain.EventType;
import java.time.Instant;

public record EventResponse(
        Long id,
        Long groupId,
        String title,
        EventType eventType,
        String location,
        Instant startTime,
        Instant endTime,
        Integer capacity,
        String notes,
        Long createdByUserId,
        Instant createdAt
) {}