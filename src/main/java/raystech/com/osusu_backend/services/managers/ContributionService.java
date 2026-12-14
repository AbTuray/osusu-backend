package raystech.com.osusu_backend.services.managers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.ContributionResponse;
import raystech.com.osusu_backend.dtos.RecordContributionRequest;
import raystech.com.osusu_backend.models.*;
import raystech.com.osusu_backend.repositories.*;
import raystech.com.osusu_backend.services.ContributionServiceInterface;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;
import raystech.com.osusu_backend.services.AuditLogServiceInterface;

import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.transaction.annotation.Isolation;
import raystech.com.osusu_backend.dtos.PeriodCollectionSummary;
import raystech.com.osusu_backend.dtos.CycleMemberResponse;

@Service
@Validated
@Transactional(readOnly = true)
public class ContributionService implements ContributionServiceInterface {
    private final ContributionRepository contributions;
    private final ContributionPeriodRepository periods;
    private final CycleMemberRepository participants;
    private final OsusuGroupRepository groups;
    private final OsusuGroupServiceInterface groupService;
    private final AuditLogServiceInterface audit;

    public ContributionService(ContributionRepository contributions, ContributionPeriodRepository periods,
            CycleMemberRepository participants, OsusuGroupRepository groups,
            OsusuGroupServiceInterface groupService, AuditLogServiceInterface audit) {
        this.contributions = contributions;
        this.periods = periods;
        this.participants = participants;
        this.groups = groups;
        this.groupService = groupService;
        this.audit = audit;
    }

    @Override
    @Transactional
    public ContributionResponse recordContribution(Long groupId, Long periodId, RecordContributionRequest request) {
        var owned = groupService.getMyGroup(groupId);
        // Serialize payment recording with other group writes, including future payouts.
        var group = groups.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        if (!group.getMaster().getId().equals(owned.masterId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        ContributionPeriods period = findPeriod(groupId, periodId);
        var cycle = period.getCycle();
        if (group.getStatus() != GroupStatus.ACTIVE || cycle.getStatus() != CycleStatus.ACTIVE
                || period.getStatus() != PeriodStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Period is not accepting contributions");
        }
        LocalDate today = LocalDate.now();
        if (request.getPaidOn().isAfter(today) || request.getPaidOn().isBefore(period.getStartDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Payment date must be between the period start date and today");
        }
        // Late payments are allowed until payout closes the period.
        if (request.getAmount().compareTo(cycle.getContributionAmount()) != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Amount must equal the cycle's full contribution amount");
        }
        CycleMembers participant = participants.findByIdAndCycle_Id(request.getCycleMemberId(), cycle.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cycle participant not found"));
        if (contributions.existsByPeriod_IdAndCycleMember_Id(periodId, participant.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Participant has already paid for this period");
        }
        Contributions payment = new Contributions();
        payment.setPeriod(period);
        payment.setCycleMember(participant);
        payment.setAmount(cycle.getContributionAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentReference(request.getPaymentReference() == null ? null : request.getPaymentReference().strip());
        payment.setPaidOn(request.getPaidOn());
        payment.setRecordedBy(group.getMaster());
        var saved = contributions.save(payment);
        audit.recordEvent(group, group.getMaster(), AuditAction.CONTRIBUTION_RECORDED, saved.getId());
        return ContributionResponse.from(saved);
    }

    @Override
    public Page<ContributionResponse> getContributions(Long groupId, Long periodId, int page, int size) {
        groupService.getMyGroup(groupId);
        findPeriod(groupId, periodId);
        return contributions.findByPeriod_Id(periodId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "recordedAt", "id")))
                .map(ContributionResponse::from);
    }

    private ContributionPeriods findPeriod(Long groupId, Long periodId) {
        return periods.findByIdAndCycle_Group_Id(periodId, groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Period not found"));
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PeriodCollectionSummary getCollectionSummary(Long groupId, Long periodId) {
        groupService.getMyGroup(groupId);
        var period = findPeriod(groupId, periodId);
        var cycle = period.getCycle();
        long count = participants.countByCycle_Id(cycle.getId());
        var totals = contributions.getCollectionTotals(periodId);
        long paid = totals.getPaidCount();
        BigDecimal collected = totals.getCollectedTotal();
        BigDecimal expected = period.getExpectedTotal();
        BigDecimal outstanding = expected.subtract(collected).max(BigDecimal.ZERO);
        boolean complete = count >= 2 && paid == count && collected.compareTo(expected) == 0
                && expected.compareTo(cycle.getContributionAmount().multiply(BigDecimal.valueOf(count))) == 0;
        boolean ready = complete && period.getStatus() == PeriodStatus.PENDING
                && cycle.getStatus() == CycleStatus.ACTIVE
                && cycle.getGroup().getStatus() == GroupStatus.ACTIVE
                && !period.getStartDate().isAfter(LocalDate.now())
                && !periods.existsByCycle_IdAndPeriodNumberLessThanAndStatusNot(
                        cycle.getId(), period.getPeriodNumber(), PeriodStatus.COMPLETED);
        return new PeriodCollectionSummary(periodId, cycle.getId(), cycle.getCurrency(), count,
                paid, Math.max(0, count - paid), expected, collected, outstanding, complete, ready);
    }

    @Override
    public Page<CycleMemberResponse> getUnpaidParticipants(Long groupId, Long periodId, int page, int size) {
        groupService.getMyGroup(groupId);
        var period = findPeriod(groupId, periodId);
        Long cycleId = period.getCycle().getId();
        return participants.findUnpaidParticipants(cycleId, periodId, PageRequest.of(page, size))
                .map(participant -> {
                    var member = participant.getGroupMember();
                    var user = member.getUser();
                    return new CycleMemberResponse(participant.getId(), cycleId, member.getId(),
                            user.getId(), user.getFullName(), participant.getPayoutPosition());
                });
    }

}
