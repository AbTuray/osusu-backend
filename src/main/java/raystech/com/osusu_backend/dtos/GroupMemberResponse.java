package raystech.com.osusu_backend.dtos;

import raystech.com.osusu_backend.models.MembershipStatus;

import java.time.Instant;

public record GroupMemberResponse(
        Long id,
        Long groupId,
        Long userId,
        String fullName,
        MembershipStatus status,
        Instant joinedAt
) {
}
