package org.example.badminton.dto.attendance;

import jakarta.validation.constraints.NotNull;
import org.example.badminton.domain.AttendanceStatus;

public record AttendanceCreateRequest(
        @NotNull Long eventId,
        @NotNull Long userId,
        @NotNull AttendanceStatus status,
        String note
) {}