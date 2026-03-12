package org.example.badminton.dto.announcement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnnouncementCreateRequest(
        @NotNull Long groupId,
        @NotNull Long createdByUserId,
        @NotBlank String title,
        @NotBlank String content,
        boolean pinned
) {}