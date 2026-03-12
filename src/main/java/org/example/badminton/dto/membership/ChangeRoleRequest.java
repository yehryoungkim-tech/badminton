package org.example.badminton.dto.membership;

import jakarta.validation.constraints.NotNull;
import org.example.badminton.domain.MembershipRole;

public record ChangeRoleRequest(
        @NotNull MembershipRole role
) {}