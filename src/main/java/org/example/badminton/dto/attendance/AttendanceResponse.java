package org.example.badminton.dto.attendance;

import org.example.badminton.domain.AttendanceStatus;

import java.time.Instant;

public record AttendanceResponse(
        Long id,
        Long eventId,
        Long userId,
        AttendanceStatus status,
        Instant checkedInAt,
        String note
) {}