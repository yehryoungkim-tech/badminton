package org.example.badminton.dto.announcement;

import java.time.Instant;

public record AnnouncementResponse(
        Long id,
        Long groupId,
        String title,
        String content,
        boolean pinned,
        Long createdByUserId,
        Instant createdAt
) {}