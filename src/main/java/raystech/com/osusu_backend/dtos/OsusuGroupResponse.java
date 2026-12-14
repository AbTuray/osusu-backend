package raystech.com.osusu_backend.dtos;

import raystech.com.osusu_backend.models.ContributionFrequency;
import raystech.com.osusu_backend.models.GroupStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OsusuGroupResponse(
        Long id,
        String name,
        String description,
        Long masterId,
        BigDecimal contributionAmount,
        String currency,
        ContributionFrequency frequency,
        Integer maxMembers,
        GroupStatus status,
        Instant createdAt
) {
}
