package org.example.badminton.dto.attendance;

import jakarta.validation.constraints.NotNull;
import org.example.badminton.domain.AttendanceStatus;

public record UpdateStatusRequest(
        @NotNull AttendanceStatus status
) {}