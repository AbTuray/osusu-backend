package raystech.com.osusu_backend.dtos;

import raystech.com.osusu_backend.models.PaymentMethod;
import raystech.com.osusu_backend.models.Payouts;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record PayoutResponse(Long id, Long periodId, Long cycleId, Long recipientUserId,
        String recipientName, BigDecimal amount, String currency, PaymentMethod paymentMethod,
        String paymentReference, LocalDate paidOn, Long recordedById, Instant recordedAt) {
    public static PayoutResponse from(Payouts payout) {
        var period = payout.getPeriod();
        var recipient = period.getRecipient().getGroupMember().getUser();
        return new PayoutResponse(payout.getId(), period.getId(), period.getCycle().getId(), recipient.getId(),
                recipient.getFullName(), payout.getAmount(), period.getCycle().getCurrency(), payout.getPaymentMethod(),
                payout.getPaymentReference(), payout.getPaidOn(), payout.getRecordedBy().getId(), payout.getRecordedAt());
    }
}
