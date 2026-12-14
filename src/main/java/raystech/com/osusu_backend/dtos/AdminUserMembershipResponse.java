package raystech.com.osusu_backend.dtos;

import raystech.com.osusu_backend.models.MembershipStatus;

import java.time.Instant;

public record AdminUserMembershipResponse(Long membershipId, Long groupId, String groupName,
        MembershipStatus status, Instant joinedAt) {
}
