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

class ContributionServiceTests {
    private final ContributionRepository payments = mock(ContributionRepository.class);
    private final ContributionPeriodRepository periods = mock(ContributionPeriodRepository.class);
    private final CycleMemberRepository participants = mock(CycleMemberRepository.class);
    private final OsusuGroupRepository groups = mock(OsusuGroupRepository.class);
    private final OsusuGroupServiceInterface access = mock(OsusuGroupServiceInterface.class);
    private final AuditLogServiceInterface audit = mock(AuditLogServiceInterface.class);
    private final ContributionService service = new ContributionService(payments, periods, participants, groups, access, audit);
    private final ContributionPeriods period = mock(ContributionPeriods.class, RETURNS_DEEP_STUBS);
    private final RecordContributionRequest request = new RecordContributionRequest();

    @BeforeEach
    void setUp() {
        var group = mock(OsusuGroups.class, RETURNS_DEEP_STUBS);
        when(group.getMaster().getId()).thenReturn(7L);
        when(group.getStatus()).thenReturn(GroupStatus.ACTIVE);
        when(access.getMyGroup(5L)).thenReturn(new OsusuGroupResponse(5L, "Group", null, 7L,
                new BigDecimal("100.00"), "SLE", ContributionFrequency.WEEKLY, 10, GroupStatus.ACTIVE, null));
        when(groups.findByIdForUpdate(5L)).thenReturn(Optional.of(group));
        when(period.getId()).thenReturn(8L);
        when(period.getStatus()).thenReturn(PeriodStatus.PENDING);
        when(period.getStartDate()).thenReturn(LocalDate.now());
        when(period.getCycle().getId()).thenReturn(3L);
        when(period.getCycle().getStatus()).thenReturn(CycleStatus.ACTIVE);
        when(period.getCycle().getContributionAmount()).thenReturn(new BigDecimal("100.00"));
        when(periods.findByIdAndCycle_Group_Id(8L, 5L)).thenReturn(Optional.of(period));
        var participant = mock(CycleMembers.class, RETURNS_DEEP_STUBS);
        when(participant.getId()).thenReturn(6L);
        when(participant.getGroupMember().getUser().getId()).thenReturn(9L);
        when(participants.findByIdAndCycle_Id(6L, 3L)).thenReturn(Optional.of(participant));
        when(payments.save(any())).thenAnswer(call -> call.getArgument(0));
        request.setCycleMemberId(6L);
        request.setAmount(new BigDecimal("100.0"));
        request.setPaymentMethod(PaymentMethod.CASH);
        request.setPaidOn(LocalDate.now());
    }

    @Test
    void recordsFullPaymentAndAssignsOwnerAsRecorder() {
        var result = service.recordContribution(5L, 8L, request);
        assertEquals(new BigDecimal("100.00"), result.amount());
        assertEquals(7L, result.recordedById());
        assertEquals(9L, result.userId());
        verify(payments).save(any(Contributions.class));
    }

    @Test
    void rejectsPartialPayment() {
        request.setAmount(new BigDecimal("50.00"));
        assertRejected(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsDuplicatePayment() {
        when(payments.existsByPeriod_IdAndCycleMember_Id(8L, 6L)).thenReturn(true);
        assertRejected(HttpStatus.CONFLICT);
    }

    @Test
    void rejectsParticipantFromAnotherCycle() {
        when(participants.findByIdAndCycle_Id(6L, 3L)).thenReturn(Optional.empty());
        assertRejected(HttpStatus.NOT_FOUND);
    }

    @Test
    void rejectsPaymentBeforePeriodStart() {
        request.setPaidOn(LocalDate.now().minusDays(1));
        assertRejected(HttpStatus.BAD_REQUEST);
    }

    private void assertRejected(HttpStatus status) {
        var error = assertThrows(ResponseStatusException.class,
                () -> service.recordContribution(5L, 8L, request));
        assertEquals(status, error.getStatusCode());
        verify(payments, never()).save(any());
    }

    @Test
    void partialCollectionReportsOutstandingAndUnpaidCounts() {
        summaryTotals(3, 2, "200.00", "300.00");
        var summary = service.getCollectionSummary(5L, 8L);
        assertEquals(1, summary.unpaidCount());
        assertEquals(new BigDecimal("100.00"), summary.outstandingTotal());
        assertFalse(summary.collectionComplete());
        assertFalse(summary.readyForPayout());
    }

    @Test
    void fullCollectionIsReadyForPendingActivePeriod() {
        summaryTotals(3, 3, "300.00", "300.00");
        var summary = service.getCollectionSummary(5L, 8L);
        assertTrue(summary.collectionComplete());
        assertTrue(summary.readyForPayout());
        assertEquals(0, summary.unpaidCount());
    }

    @Test
    void completedPeriodIsNotReadyForAnotherPayout() {
        summaryTotals(3, 3, "300.00", "300.00");
        when(period.getStatus()).thenReturn(PeriodStatus.COMPLETED);
        assertFalse(service.getCollectionSummary(5L, 8L).readyForPayout());
    }

    @Test
    void matchingTotalWithoutAllParticipantsIsNotComplete() {
        summaryTotals(3, 2, "300.00", "300.00");
        assertFalse(service.getCollectionSummary(5L, 8L).collectionComplete());
    }

    private void summaryTotals(long count, long paid, String collected, String expected) {
        when(participants.countByCycle_Id(3L)).thenReturn(count);
        when(period.getExpectedTotal()).thenReturn(new BigDecimal(expected));
        when(period.getCycle().getCurrency()).thenReturn("SLE");
        when(period.getCycle().getGroup().getStatus()).thenReturn(GroupStatus.ACTIVE);
        var totals = mock(ContributionRepository.CollectionTotals.class);
        when(totals.getPaidCount()).thenReturn(paid);
        when(totals.getCollectedTotal()).thenReturn(new BigDecimal(collected));
        when(payments.getCollectionTotals(8L)).thenReturn(totals);
    }
}
