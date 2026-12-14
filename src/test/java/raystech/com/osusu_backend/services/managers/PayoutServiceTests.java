package raystech.com.osusu_backend.services.managers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.*;
import raystech.com.osusu_backend.models.*;
import raystech.com.osusu_backend.repositories.*;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;
import raystech.com.osusu_backend.services.AuditLogServiceInterface;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PayoutServiceTests {
    private final PayoutRepository payouts = mock(PayoutRepository.class);
    private final ContributionPeriodRepository periods = mock(ContributionPeriodRepository.class);
    private final ContributionRepository contributions = mock(ContributionRepository.class);
    private final CycleMemberRepository participants = mock(CycleMemberRepository.class);
    private final OsusuGroupRepository groups = mock(OsusuGroupRepository.class);
    private final OsusuGroupServiceInterface access = mock(OsusuGroupServiceInterface.class);
    private final AuditLogServiceInterface audit = mock(AuditLogServiceInterface.class);
    private final PayoutService service = new PayoutService(payouts, periods, contributions, participants, groups, access, audit);
    private final OsusuGroups group = mock(OsusuGroups.class, RETURNS_DEEP_STUBS);
    private final OsusuCycles cycle = new OsusuCycles();
    private final ContributionPeriods period = new ContributionPeriods();
    private final ContributionRepository.CollectionTotals totals = mock(ContributionRepository.CollectionTotals.class);
    private final RecordPayoutRequest request = new RecordPayoutRequest();

    @BeforeEach
    void setUp() {
        org.springframework.test.util.ReflectionTestUtils.setField(cycle, "id", 3L);
        org.springframework.test.util.ReflectionTestUtils.setField(period, "id", 8L);
        cycle.setStatus(CycleStatus.ACTIVE);
        cycle.setContributionAmount(new BigDecimal("100.00"));
        cycle.setCurrency("SLE");
        cycle.setGroup(group);
        period.setCycle(cycle);
        period.setPeriodNumber(1);
        period.setStartDate(LocalDate.now());
        period.setExpectedTotal(new BigDecimal("200.00"));
        var recipient = mock(CycleMembers.class, RETURNS_DEEP_STUBS);
        when(recipient.getGroupMember().getUser().getId()).thenReturn(9L);
        period.setRecipient(recipient);
        when(group.getStatus()).thenReturn(GroupStatus.ACTIVE);
        when(group.getMaster().getId()).thenReturn(7L);
        when(access.getMyGroup(5L)).thenReturn(new OsusuGroupResponse(5L, "Group", null, 7L,
                new BigDecimal("100.00"), "SLE", ContributionFrequency.WEEKLY, 10, GroupStatus.ACTIVE, null));
        when(groups.findByIdForUpdate(5L)).thenReturn(Optional.of(group));
        when(periods.findByIdAndCycle_Group_Id(8L, 5L)).thenReturn(Optional.of(period));
        when(participants.countByCycle_Id(3L)).thenReturn(2L);
        when(periods.countByCycle_Id(3L)).thenReturn(2L);
        when(contributions.getCollectionTotals(8L)).thenReturn(totals);
        when(totals.getPaidCount()).thenReturn(2L);
        when(totals.getCollectedTotal()).thenReturn(new BigDecimal("200.00"));
        when(contributions.findLatestPaymentDate(8L)).thenReturn(LocalDate.now());
        when(payouts.save(any())).thenAnswer(call -> call.getArgument(0));
        request.setPaymentMethod(PaymentMethod.CASH);
        request.setPaidOn(LocalDate.now());
    }

    @Test
    void fullyFundedPeriodPaysAssignedRecipientAndCloses() {
        var response = service.recordPayout(5L, 8L, request);
        assertEquals(9L, response.recipientUserId());
        assertEquals(new BigDecimal("200.00"), response.amount());
        assertEquals(PeriodStatus.COMPLETED, period.getStatus());
        assertEquals(CycleStatus.ACTIVE, cycle.getStatus());
        verify(group, never()).setStatus(GroupStatus.DRAFT);
    }

    @Test
    void finalPayoutCompletesCycleAndReopensGroupPreparation() {
        when(periods.countByCycle_IdAndStatus(3L, PeriodStatus.COMPLETED)).thenReturn(2L);
        service.recordPayout(5L, 8L, request);
        assertEquals(CycleStatus.COMPLETED, cycle.getStatus());
        assertNotNull(cycle.getCompletedAt());
        verify(group).setStatus(GroupStatus.DRAFT);
    }

    @Test
    void rejectsDuplicatePayout() {
        when(payouts.existsByPeriod_Id(8L)).thenReturn(true);
        assertRejected(HttpStatus.CONFLICT);
    }

    @Test
    void rejectsUnderfundedPeriod() {
        when(totals.getPaidCount()).thenReturn(1L);
        assertRejected(HttpStatus.CONFLICT);
    }

    @Test
    void rejectsSkippedPayoutTurn() {
        when(periods.existsByCycle_IdAndPeriodNumberLessThanAndStatusNot(3L, 1, PeriodStatus.COMPLETED))
                .thenReturn(true);
        assertRejected(HttpStatus.CONFLICT);
    }

    @Test
    void rejectsPayoutBeforeLatestContributionDate() {
        request.setPaidOn(LocalDate.now().minusDays(1));
        assertRejected(HttpStatus.BAD_REQUEST);
    }

    private void assertRejected(HttpStatus status) {
        var error = assertThrows(ResponseStatusException.class, () -> service.recordPayout(5L, 8L, request));
        assertEquals(status, error.getStatusCode());
        verify(payouts, never()).save(any());
        assertEquals(PeriodStatus.PENDING, period.getStatus());
    }
}
