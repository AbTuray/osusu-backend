package raystech.com.osusu_backend.services.managers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.*;
import raystech.com.osusu_backend.models.*;
import raystech.com.osusu_backend.repositories.*;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OsusuCycleServiceTests {
    private final OsusuCycleRepository cycles = mock(OsusuCycleRepository.class);
    private final CycleMemberRepository participants = mock(CycleMemberRepository.class);
    private final OsusuGroupRepository groups = mock(OsusuGroupRepository.class);
    private final GroupMemberRepository memberships = mock(GroupMemberRepository.class);
    private final OsusuGroupServiceInterface ownerAccess = mock(OsusuGroupServiceInterface.class);
    private final ContributionPeriodRepository periods = mock(ContributionPeriodRepository.class);
    private final OsusuCycleService service = new OsusuCycleService(cycles, participants, groups, memberships, ownerAccess, periods);
    private final OsusuGroups group = mock(OsusuGroups.class);
    private final CreateOsusuCycleRequest request = new CreateOsusuCycleRequest();

    @BeforeEach
    void setUp() {
        Users owner = mock(Users.class);
        when(owner.getId()).thenReturn(7L);
        when(group.getId()).thenReturn(5L);
        when(group.getMaster()).thenReturn(owner);
        when(group.getStatus()).thenReturn(GroupStatus.DRAFT);
        when(group.getMaxMembers()).thenReturn(10);
        when(group.getContributionAmount()).thenReturn(new BigDecimal("100.00"));
        when(group.getCurrency()).thenReturn("SLE");
        when(group.getFrequency()).thenReturn(ContributionFrequency.WEEKLY);
        when(ownerAccess.getMyGroup(5L)).thenReturn(new OsusuGroupResponse(5L, "Group", null,
                7L, new BigDecimal("100.00"), "SLE", ContributionFrequency.WEEKLY, 10, GroupStatus.DRAFT, null));
        when(groups.findByIdForUpdate(5L)).thenReturn(Optional.of(group));
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setMemberIdsInPayoutOrder(List.of(4L, 2L));
    }

    @Test
    void creationPreservesRequestedOrderAndSnapshotsTerms() {
        GroupMembers first = member(4L);
        GroupMembers second = member(2L);
        when(memberships.findAllById(any())).thenReturn(List.of(second, first));
        when(cycles.findHighestCycleNumber(5L)).thenReturn(0);
        when(cycles.save(any())).thenAnswer(call -> call.getArgument(0));
        var result = service.createCycle(5L, request);
        assertEquals(new BigDecimal("100.00"), result.contributionAmount());
        assertEquals(CycleStatus.DRAFT, result.status());
        assertEquals(2, result.participantCount());
        verify(participants).saveAll(argThat(rows -> {
            var iterator = rows.iterator();
            var one = iterator.next();
            var two = iterator.next();
            return one.getGroupMember() == first && one.getPayoutPosition() == 1
                    && two.getGroupMember() == second && two.getPayoutPosition() == 2;
        }));
    }

    @Test
    void overlappingCycleIsRejectedBeforeSaving() {
        when(cycles.existsByGroup_IdAndStatusIn(eq(5L), any())).thenReturn(true);
        var error = assertThrows(ResponseStatusException.class, () -> service.createCycle(5L, request));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(cycles, never()).save(any());
        verifyNoInteractions(participants, memberships);
    }

    @Test
    void inactiveParticipantIsRejectedBeforeSaving() {
        GroupMembers inactive = member(4L);
        when(inactive.getStatus()).thenReturn(MembershipStatus.REMOVED);
        GroupMembers active = member(2L);
        when(memberships.findAllById(any())).thenReturn(List.of(inactive, active));
        var error = assertThrows(ResponseStatusException.class, () -> service.createCycle(5L, request));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(cycles, never()).save(any());
    }

    private GroupMembers member(Long id) {
        GroupMembers member = mock(GroupMembers.class);
        when(member.getId()).thenReturn(id);
        when(member.getGroup()).thenReturn(group);
        when(member.getStatus()).thenReturn(MembershipStatus.ACTIVE);
        return member;
    }

    @Test
    void startGeneratesMonthlyPeriodsWithoutMonthEndDrift() {
        OsusuCycles cycle = new OsusuCycles();
        cycle.setGroup(group);
        cycle.setStartDate(LocalDate.of(LocalDate.now().getYear() + 1, 1, 31));
        cycle.setFrequency(ContributionFrequency.MONTHLY);
        cycle.setContributionAmount(new BigDecimal("100.00"));
        when(cycles.findByIdAndGroup_Id(3L, 5L)).thenReturn(Optional.of(cycle));
        CycleMembers first = new CycleMembers();
        first.setGroupMember(member(4L));
        first.setPayoutPosition(1);
        CycleMembers second = new CycleMembers();
        second.setGroupMember(member(2L));
        second.setPayoutPosition(2);
        when(participants.findByCycle_IdOrderByPayoutPositionAsc(3L)).thenReturn(List.of(first, second));

        var result = service.startCycle(5L, 3L);

        assertEquals(CycleStatus.ACTIVE, result.status());
        verify(group).setStatus(GroupStatus.ACTIVE);
        verify(periods).saveAll(argThat(rows -> {
            var iterator = rows.iterator();
            var one = iterator.next();
            var two = iterator.next();
            return one.getRecipient() == first && two.getRecipient() == second
                    && one.getDueDate().equals(cycle.getStartDate().plusMonths(1).minusDays(1))
                    && two.getStartDate().equals(cycle.getStartDate().plusMonths(1))
                    && two.getDueDate().equals(cycle.getStartDate().plusMonths(2).minusDays(1))
                    && one.getExpectedTotal().compareTo(new BigDecimal("200.00")) == 0;
        }));
    }

    @Test
    void activeCycleCannotBeStartedAgain() {
        OsusuCycles cycle = new OsusuCycles();
        cycle.setStatus(CycleStatus.ACTIVE);
        when(cycles.findByIdAndGroup_Id(3L, 5L)).thenReturn(Optional.of(cycle));

        var error = assertThrows(ResponseStatusException.class, () -> service.startCycle(5L, 3L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(periods, never()).saveAll(any());
    }

    @Test
    void draftCancellationPreservesHistoryAndDoesNotChangeGroupState() {
        OsusuCycles cycle = new OsusuCycles();
        cycle.setGroup(group);
        when(cycles.findByIdAndGroup_Id(3L, 5L)).thenReturn(Optional.of(cycle));
        when(participants.countByCycle_Id(3L)).thenReturn(2L);

        var result = service.cancelDraftCycle(5L, 3L);

        assertEquals(CycleStatus.CANCELLED, cycle.getStatus());
        assertEquals(2L, result.participantCount());
        verify(cycles, never()).delete(any());
        verify(participants).countByCycle_Id(3L);
        verifyNoMoreInteractions(participants);
        verify(group, never()).setStatus(any());
    }

    @Test
    void activeCycleCannotBeCancelled() {
        OsusuCycles cycle = new OsusuCycles();
        cycle.setStatus(CycleStatus.ACTIVE);
        when(cycles.findByIdAndGroup_Id(3L, 5L)).thenReturn(Optional.of(cycle));

        var error = assertThrows(ResponseStatusException.class, () -> service.cancelDraftCycle(5L, 3L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(CycleStatus.ACTIVE, cycle.getStatus());
    }

    @Test
    void draftWithExistingPeriodsCannotBeCancelled() {
        OsusuCycles cycle = new OsusuCycles();
        when(cycles.findByIdAndGroup_Id(3L, 5L)).thenReturn(Optional.of(cycle));
        when(periods.existsByCycle_Id(3L)).thenReturn(true);

        var error = assertThrows(ResponseStatusException.class, () -> service.cancelDraftCycle(5L, 3L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(CycleStatus.DRAFT, cycle.getStatus());
    }
}
