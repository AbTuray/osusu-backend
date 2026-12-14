package raystech.com.osusu_backend.dtos;

import raystech.com.osusu_backend.models.InvitationStatus;

import java.time.Instant;

public record InvitationResponse(
        Long id,
        Long groupId,
        String phoneNumber,
        InvitationStatus status,
        Instant expiresAt,
        Instant createdAt,
        Instant acceptedAt
) {
}
