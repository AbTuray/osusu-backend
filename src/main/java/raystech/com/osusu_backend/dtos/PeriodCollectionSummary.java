package raystech.com.osusu_backend.dtos;

import java.math.BigDecimal;

public record PeriodCollectionSummary(Long periodId, Long cycleId, String currency,
        long participantCount, long paidCount, long unpaidCount,
        BigDecimal expectedTotal, BigDecimal collectedTotal, BigDecimal outstandingTotal,
        boolean collectionComplete, boolean readyForPayout) {
}
