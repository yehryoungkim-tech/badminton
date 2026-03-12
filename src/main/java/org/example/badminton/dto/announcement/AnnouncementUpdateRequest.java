package org.example.badminton.dto.announcement;

public record AnnouncementUpdateRequest(
        String title,
        String content,
        boolean pinned
) {}