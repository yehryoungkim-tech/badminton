package org.example.badminton.dto.event;

import org.example.badminton.domain.EventType;

import java.time.Instant;

public record EventUpdateRequest(
        String title,
        EventType eventType,
        String location,
        Instant startTime,
        Instant endTime,
        Integer capacity,
        String notes
) {}