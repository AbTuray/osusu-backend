package raystech.com.osusu_backend.services.managers;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.*;
import raystech.com.osusu_backend.models.*;
import raystech.com.osusu_backend.repositories.*;
import raystech.com.osusu_backend.services.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Service
@Validated
@Transactional(readOnly = true)
public class PayoutService implements PayoutServiceInterface {
    private final PayoutRepository payouts;
    private final ContributionPeriodRepository periods;
    private final ContributionRepository contributions;
    private final CycleMemberRepository participants;
    private final OsusuGroupRepository groups;
    private final OsusuGroupServiceInterface groupService;
    private final AuditLogServiceInterface audit;

    public PayoutService(PayoutRepository payouts, ContributionPeriodRepository periods,
            ContributionRepository contributions, CycleMemberRepository participants,
            OsusuGroupRepository groups, OsusuGroupServiceInterface groupService, AuditLogServiceInterface audit) {
        this.payouts = payouts;
        this.periods = periods;
        this.contributions = contributions;
        this.participants = participants;
        this.groups = groups;
        this.groupService = groupService;
        this.audit = audit;
    }

    @Override
    @Transactional
    public PayoutResponse recordPayout(Long groupId, Long periodId, RecordPayoutRequest request) {
        var owned = groupService.getMyGroup(groupId);
        var group = groups.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        if (!group.getMaster().getId().equals(owned.masterId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        var period = findPeriod(groupId, periodId);
        var cycle = period.getCycle();
        if (group.getStatus() != GroupStatus.ACTIVE || cycle.getStatus() != CycleStatus.ACTIVE
                || period.getStatus() != PeriodStatus.PENDING || payouts.existsByPeriod_Id(periodId)) {
            throw conflict("Period is not eligible for payout or already paid out");
        }
        if (periods.existsByCycle_IdAndPeriodNumberLessThanAndStatusNot(
                cycle.getId(), period.getPeriodNumber(), PeriodStatus.COMPLETED)) {
            throw conflict("Earlier payout turns must be completed first");
        }
        long count = participants.countByCycle_Id(cycle.getId());
        var totals = contributions.getCollectionTotals(periodId);
        if (count < 2 || totals.getPaidCount() != count
                || totals.getCollectedTotal().compareTo(period.getExpectedTotal()) != 0
                || period.getExpectedTotal().compareTo(cycle.getContributionAmount().multiply(BigDecimal.valueOf(count))) != 0
                || periods.countByCycle_Id(cycle.getId()) != count) {
            throw conflict("Every participant must pay in full before payout");
        }
        LocalDate latestPayment = contributions.findLatestPaymentDate(periodId);
        LocalDate paidOn = request.getPaidOn();
        if (paidOn.isAfter(LocalDate.now()) || paidOn.isBefore(period.getStartDate())
                || latestPayment == null || paidOn.isBefore(latestPayment)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Payout date must be on or after the period start and all contribution dates, and not in the future");
        }
        Payouts payout = new Payouts();
        payout.setPeriod(period);
        payout.setAmount(period.getExpectedTotal());
        payout.setPaymentMethod(request.getPaymentMethod());
        payout.setPaymentReference(request.getPaymentReference() == null ? null : request.getPaymentReference().strip());
        payout.setPaidOn(paidOn);
        payout.setRecordedBy(group.getMaster());
        var saved = payouts.save(payout);
        audit.recordEvent(group, group.getMaster(), AuditAction.PAYOUT_RECORDED, saved.getId());
        period.setStatus(PeriodStatus.COMPLETED);
        // Flush this period's status so the following count includes it.
        periods.flush();
        if (periods.countByCycle_IdAndStatus(cycle.getId(), PeriodStatus.COMPLETED) == count) {
            cycle.setStatus(CycleStatus.COMPLETED);
            cycle.setCompletedAt(Instant.now());
            // Reopen group preparation for its next round.
            group.setStatus(GroupStatus.DRAFT);
        }
        return PayoutResponse.from(saved);
    }

    @Override
    public PayoutResponse getPayout(Long groupId, Long periodId) {
        groupService.getMyGroup(groupId);
        findPeriod(groupId, periodId);
        return payouts.findByPeriod_Id(periodId).map(PayoutResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payout not recorded"));
    }

    private ContributionPeriods findPeriod(Long groupId, Long periodId) {
        return periods.findByIdAndCycle_Group_Id(periodId, groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Period not found"));
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

}
