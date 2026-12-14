package raystech.com.osusu_backend.dtos;

import java.math.BigDecimal;

public record AdminUserSavingsSummary(Long userId, String currency,
        BigDecimal totalContributed, BigDecimal totalReceived) {
}
