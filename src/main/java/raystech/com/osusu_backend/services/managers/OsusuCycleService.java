package raystech.com.osusu_backend.services.managers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.*;
import raystech.com.osusu_backend.models.*;
import raystech.com.osusu_backend.repositories.*;
import raystech.com.osusu_backend.services.OsusuCycleServiceInterface;
import raystech.com.osusu_backend.services.OsusuGroupServiceInterface;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.math.BigDecimal;

@Service
@Validated
@Transactional(readOnly = true)
public class OsusuCycleService implements OsusuCycleServiceInterface {
    private final OsusuCycleRepository cycles;
    private final CycleMemberRepository participants;
    private final OsusuGroupRepository groups;
    private final GroupMemberRepository memberships;
    private final OsusuGroupServiceInterface groupService;
    private final ContributionPeriodRepository periods;

    public OsusuCycleService(OsusuCycleRepository cycles, CycleMemberRepository participants,
                             OsusuGroupRepository groups, GroupMemberRepository memberships,
                             OsusuGroupServiceInterface groupService, ContributionPeriodRepository periods) {
        this.cycles = cycles;
        this.participants = participants;
        this.groups = groups;
        this.memberships = memberships;
        this.groupService = groupService;
        this.periods = periods;
    }

    @Override
    @Transactional
    public OsusuCycleResponse createCycle(Long groupId, CreateOsusuCycleRequest request) {
        var owned = groupService.getMyGroup(groupId);
        OsusuGroups group = groups.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        if (!group.getMaster().getId().equals(owned.masterId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        if (group.getStatus() == GroupStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Closed groups cannot create cycles");
        }
        if (cycles.existsByGroup_IdAndStatusIn(groupId, List.of(CycleStatus.DRAFT, CycleStatus.ACTIVE))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Group already has a draft or active cycle");
        }
        List<Long> order = request.getMemberIdsInPayoutOrder();
        if (order.size() < 2 || order.size() > group.getMaxMembers()
                || new HashSet<>(order).size() != order.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid participant count or duplicate members");
        }
        Map<Long, GroupMembers> selected = memberships.findAllById(order).stream()
                .collect(Collectors.toMap(GroupMembers::getId, Function.identity()));
        for (Long id : order) {
            GroupMembers member = selected.get(id);
            if (member == null || !member.getGroup().getId().equals(groupId)
                    || member.getStatus() != MembershipStatus.ACTIVE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Every participant must be an active member of this group");
            }
        }
        OsusuCycles cycle = new OsusuCycles();
        cycle.setGroup(group);
        cycle.setCycleNumber(Math.addExact(cycles.findHighestCycleNumber(groupId), 1));
        cycle.setContributionAmount(group.getContributionAmount());
        cycle.setCurrency(group.getCurrency());
        cycle.setFrequency(group.getFrequency());
        cycle.setStartDate(request.getStartDate());
        OsusuCycles saved = cycles.save(cycle);
        List<CycleMembers> rows = new ArrayList<>();
        for (int index = 0; index < order.size(); index++) {
            CycleMembers participant = new CycleMembers();
            participant.setCycle(saved);
            participant.setGroupMember(selected.get(order.get(index)));
            participant.setPayoutPosition(index + 1);
            rows.add(participant);
        }
        participants.saveAll(rows);
        return toResponse(saved, rows.size());
    }

    @Override
    public Page<OsusuCycleResponse> getCycles(Long groupId, int page, int size) {
        groupService.getMyGroup(groupId);
        return cycles.findByGroup_Id(groupId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "cycleNumber")))
                .map(cycle -> toResponse(cycle, participants.countByCycle_Id(cycle.getId())));
    }

    @Override
    public OsusuCycleResponse getCycle(Long groupId, Long cycleId) {
        OsusuCycles cycle = ownedCycle(groupId, cycleId);
        return toResponse(cycle, participants.countByCycle_Id(cycleId));
    }

    @Override
    public Page<CycleMemberResponse> getCycleMembers(Long groupId, Long cycleId, int page, int size) {
        ownedCycle(groupId, cycleId);
        return participants.findByCycle_IdOrderByPayoutPositionAsc(cycleId, PageRequest.of(page, size))
                .map(participant -> {
                    var member = participant.getGroupMember();
                    return new CycleMemberResponse(participant.getId(), cycleId, member.getId(),
                            member.getUser().getId(), member.getUser().getFullName(), participant.getPayoutPosition());
                });
    }

    private OsusuCycles ownedCycle(Long groupId, Long cycleId) {
        groupService.getMyGroup(groupId);
        return cycles.findByIdAndGroup_Id(cycleId, groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cycle not found"));
    }

    @Override
    @Transactional
    public OsusuCycleResponse startCycle(Long groupId, Long cycleId) {
        groupService.getMyGroup(groupId);
        OsusuGroups group = groups.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        OsusuCycles cycle = cycles.findByIdAndGroup_Id(cycleId, groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cycle not found"));
        if (group.getStatus() == GroupStatus.CLOSED || cycle.getStatus() != CycleStatus.DRAFT
                || periods.existsByCycle_Id(cycleId)
                || cycles.existsByGroup_IdAndStatusIn(groupId, List.of(CycleStatus.ACTIVE))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cycle cannot be started in its current state");
        }
        if (cycle.getStartDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cycle start date has passed");
        }
        var ordered = participants.findByCycle_IdOrderByPayoutPositionAsc(cycleId);
        if (ordered.size() < 2 || ordered.size() > group.getMaxMembers()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid cycle participant count");
        }
        List<ContributionPeriods> generated = new ArrayList<>();
        for (int index = 0; index < ordered.size(); index++) {
            var participant = ordered.get(index);
            var member = participant.getGroupMember();
            if (participant.getPayoutPosition() != index + 1
                    || !member.getGroup().getId().equals(groupId)
                    || member.getStatus() != MembershipStatus.ACTIVE) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Cycle participants are no longer valid");
            }
            ContributionPeriods period = new ContributionPeriods();
            period.setCycle(cycle);
            period.setPeriodNumber(index + 1);
            period.setRecipient(participant);
            period.setStartDate(periodBoundary(cycle, index));
            period.setDueDate(periodBoundary(cycle, index + 1).minusDays(1));
            period.setExpectedTotal(cycle.getContributionAmount().multiply(BigDecimal.valueOf(ordered.size())));
            generated.add(period);
        }
        periods.saveAll(generated);
        cycle.setStatus(CycleStatus.ACTIVE);
        group.setStatus(GroupStatus.ACTIVE);
        return toResponse(cycle, ordered.size());
    }

    @Override
    @Transactional
    public OsusuCycleResponse cancelDraftCycle(Long groupId, Long cycleId) {
        var owned = groupService.getMyGroup(groupId);
        var group = groups.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        if (!group.getMaster().getId().equals(owned.masterId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        var cycle = cycles.findByIdAndGroup_Id(cycleId, groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cycle not found"));
        if (cycle.getStatus() != CycleStatus.DRAFT || periods.existsByCycle_Id(cycleId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only draft cycles without contribution periods can be cancelled");
        }
        // Preserve the cycle and payout order as history; do not delete them.
        cycle.setStatus(CycleStatus.CANCELLED);
        return toResponse(cycle, participants.countByCycle_Id(cycleId));
    }

    @Override
    public Page<ContributionPeriodResponse> getPeriods(Long groupId, Long cycleId, int page, int size) {
        ownedCycle(groupId, cycleId);
        return periods.findByCycle_IdOrderByPeriodNumberAsc(cycleId, PageRequest.of(page, size))
                .map(period -> {
                    var user = period.getRecipient().getGroupMember().getUser();
                    return new ContributionPeriodResponse(period.getId(), cycleId, period.getPeriodNumber(),
                            user.getId(), user.getFullName(), period.getStartDate(), period.getDueDate(),
                            period.getExpectedTotal(), period.getStatus());
                });
    }

    private LocalDate periodBoundary(OsusuCycles cycle, int offset) {
        return switch (cycle.getFrequency()) {
            case DAILY -> cycle.getStartDate().plusDays(offset);
            case WEEKLY -> cycle.getStartDate().plusWeeks(offset);
            case MONTHLY -> cycle.getStartDate().plusMonths(offset);
        };
    }

    private OsusuCycleResponse toResponse(OsusuCycles cycle, long participantCount) {
        return new OsusuCycleResponse(cycle.getId(), cycle.getGroup().getId(), cycle.getCycleNumber(),
                cycle.getContributionAmount(), cycle.getCurrency(), cycle.getFrequency(), cycle.getStartDate(),
                cycle.getStatus(), participantCount, cycle.getCreatedAt(), cycle.getCompletedAt());
    }
}
