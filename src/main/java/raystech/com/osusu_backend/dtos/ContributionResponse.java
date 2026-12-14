package raystech.com.osusu_backend.dtos;

import raystech.com.osusu_backend.models.PaymentMethod;
import raystech.com.osusu_backend.models.Contributions;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ContributionResponse(Long id, Long periodId, Long cycleMemberId,
        Long userId, String fullName, BigDecimal amount, PaymentMethod paymentMethod,
        String paymentReference, LocalDate paidOn, Long recordedById, Instant recordedAt) {
    public static ContributionResponse from(Contributions payment) {
        var user = payment.getCycleMember().getGroupMember().getUser();
        return new ContributionResponse(payment.getId(), payment.getPeriod().getId(),
                payment.getCycleMember().getId(), user.getId(), user.getFullName(), payment.getAmount(),
                payment.getPaymentMethod(), payment.getPaymentReference(), payment.getPaidOn(),
                payment.getRecordedBy().getId(), payment.getRecordedAt());
    }
}
