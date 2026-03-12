package org.example.badminton.dto.membership;

import org.example.badminton.domain.MembershipRole;
import java.time.Instant;

public record MembershipResponse(
        Long id,
        Long groupId,
        Long userId,
        MembershipRole role,
        String status,
        Instant joinedAt
) {}