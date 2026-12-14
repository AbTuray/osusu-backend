package raystech.com.osusu_backend.dtos;

import raystech.com.osusu_backend.models.PeriodStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ContributionPeriodResponse(Long id, Long cycleId, Integer periodNumber,
        Long recipientUserId, String recipientName, LocalDate startDate, LocalDate dueDate,
        BigDecimal expectedTotal, PeriodStatus status) {
}
