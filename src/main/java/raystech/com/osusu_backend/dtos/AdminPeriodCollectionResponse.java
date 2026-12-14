package raystech.com.osusu_backend.dtos;

import java.math.BigDecimal;

public record AdminPeriodCollectionResponse(Long periodId, Long cycleId, String currency,
        long paidCount, BigDecimal expectedTotal, BigDecimal collectedTotal, BigDecimal outstandingTotal) {
}
