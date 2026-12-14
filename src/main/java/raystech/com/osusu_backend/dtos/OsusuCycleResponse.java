package raystech.com.osusu_backend.dtos;

import raystech.com.osusu_backend.models.ContributionFrequency;
import raystech.com.osusu_backend.models.CycleStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record OsusuCycleResponse(
        Long id,
        Long groupId,
        Integer cycleNumber,
        BigDecimal contributionAmount,
        String currency,
        ContributionFrequency frequency,
        LocalDate startDate,
        CycleStatus status,
        long participantCount,
        Instant createdAt,
        Instant completedAt
) {
}
