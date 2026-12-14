package raystech.com.osusu_backend.services.managers;

import raystech.com.osusu_backend.dtos.AdminUserMembershipResponse;
import raystech.com.osusu_backend.dtos.AdminUserSavingsSummary;

import raystech.com.osusu_backend.dtos.InvitationResponse;
import raystech.com.osusu_backend.models.InvitationStatus;
import raystech.com.osusu_backend.models.Invitations;
import raystech.com.osusu_backend.repositories.InvitationRepository;

import raystech.com.osusu_backend.dtos.CycleMemberResponse;
import raystech.com.osusu_backend.models.CycleMembers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.models.Users;
import raystech.com.osusu_backend.models.OsusuGroups;
import raystech.com.osusu_backend.dtos.AdminOverviewResponse;
import raystech.com.osusu_backend.dtos.AuditLogResponse;
import raystech.com.osusu_backend.models.AuditAction;
import raystech.com.osusu_backend.repositories.AuditLogRepository;
import raystech.com.osusu_backend.dtos.ContributionResponse;
import raystech.com.osusu_backend.models.ContributionPeriods;
import raystech.com.osusu_backend.dtos.PayoutResponse;
import raystech.com.osusu_backend.repositories.PayoutRepository;
import raystech.com.osusu_backend.dtos.AdminPeriodCollectionResponse;
import raystech.com.osusu_backend.repositories.ContributionRepository;
import raystech.com.osusu_backend.dtos.ContributionPeriodResponse;
import raystech.com.osusu_backend.repositories.ContributionPeriodRepository;
import raystech.com.osusu_backend.dtos.OsusuCycleResponse;
import raystech.com.osusu_backend.models.OsusuCycles;
import raystech.com.osusu_backend.repositories.CycleMemberRepository;

import raystech.com.osusu_backend.dtos.GroupMemberResponse;
import raystech.com.osusu_backend.models.MembershipStatus;
import raystech.com.osusu_backend.repositories.GroupMemberRepository;
import raystech.com.osusu_backend.models.CycleStatus;
import raystech.com.osusu_backend.models.GroupStatus;
import raystech.com.osusu_backend.repositories.OsusuCycleRepository;
import raystech.com.osusu_backend.dtos.OsusuGroupResponse;
import raystech.com.osusu_backend.dtos.UserResponse;
import raystech.com.osusu_backend.repositories.OsusuGroupRepository;
import raystech.com.osusu_backend.repositories.UserRepository;
import raystech.com.osusu_backend.services.AdminReadServiceInterface;

import java.util.Map;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import raystech.com.osusu_backend.models.PeriodStatus;
import java.util.stream.Collectors;

@Service
@Validated
@Transactional(readOnly = true)
public class AdminReadService implements AdminReadServiceInterface {
    private final UserRepository users;
    private final OsusuGroupRepository groups;
    private final OsusuCycleRepository cycles;
    private final GroupMemberRepository members;
    private final CycleMemberRepository participants;
    private final ContributionPeriodRepository periods;
    private final ContributionRepository contributions;
    private final PayoutRepository payouts;
    private final AuditLogRepository auditLogs;
    private final InvitationRepository invitations;

    public AdminReadService(UserRepository users, OsusuGroupRepository groups,
            OsusuCycleRepository cycles, GroupMemberRepository members, CycleMemberRepository participants,
            ContributionPeriodRepository periods, ContributionRepository contributions, PayoutRepository payouts,
            AuditLogRepository auditLogs, InvitationRepository invitations) {
        this.users = users;
        this.groups = groups;
        this.cycles = cycles;
        this.members = members;
        this.participants = participants;
        this.periods = periods;
        this.contributions = contributions;
        this.payouts = payouts;
        this.auditLogs = auditLogs;
        this.invitations = invitations;
    }

    @Override
    public Page<InvitationResponse> getGroupInvitations(Long groupId, InvitationStatus status, int page, int size) {
        if (!groups.existsById(groupId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        var pageable = pageRequest(page, size);
        var results = status == null ? invitations.findByGroup_Id(groupId, pageable)
                : invitations.findByGroup_IdAndStatus(groupId, status, pageable);
        return results.map(invitation -> toInvitationResponse(groupId, invitation));
    }

    @Override
    public InvitationResponse getGroupInvitation(Long groupId, Long invitationId) {
        return invitations.findByIdAndGroup_Id(invitationId, groupId)
                .map(invitation -> toInvitationResponse(groupId, invitation))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitation not found"));
    }

    private InvitationResponse toInvitationResponse(Long groupId, Invitations invitation) {
        return new InvitationResponse(invitation.getId(), groupId,
                invitation.getPhoneNumber(), invitation.getStatus(), invitation.getExpiresAt(),
                invitation.getCreatedAt(), invitation.getAcceptedAt());
    }

    @Override
    public Page<AuditLogResponse> getGroupAuditLogs(Long groupId, AuditAction action, int page, int size) {
        if (!groups.existsById(groupId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        var pageable = pageRequest(page, size);
        var events = action == null ? auditLogs.findByGroup_Id(groupId, pageable)
                : auditLogs.findByGroup_IdAndAction(groupId, action, pageable);
        return events.map(event -> AuditLogResponse.from(groupId, event));
    }

    @Override
    public PayoutResponse getPeriodPayout(Long groupId, Long periodId) {
        return payouts.findByPeriod_IdAndPeriod_Cycle_Group_Id(periodId, groupId)
                .map(PayoutResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payout not found"));
    }

    @Override
    public AdminPeriodCollectionResponse getPeriodCollection(Long groupId, Long periodId) {
        var period = findPeriod(groupId, periodId);
        var totals = contributions.getCollectionTotals(periodId);
        var expected = period.getExpectedTotal();
        var collected = totals.getCollectedTotal();
        var cycle = period.getCycle();
        return new AdminPeriodCollectionResponse(periodId, cycle.getId(), cycle.getCurrency(),
                totals.getPaidCount(), expected, collected, expected.subtract(collected).max(BigDecimal.ZERO));
    }

    @Override
    public Page<ContributionResponse> getPeriodContributions(Long groupId, Long periodId, int page, int size) {
        findPeriod(groupId, periodId);
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "recordedAt", "id"));
        return contributions.findByPeriod_Id(periodId, pageable).map(ContributionResponse::from);
    }

    @Override
    public Page<CycleMemberResponse> getUnpaidParticipants(Long groupId, Long periodId, int page, int size) {
        Long cycleId = findPeriod(groupId, periodId).getCycle().getId();
        return participants.findUnpaidParticipants(cycleId, periodId, PageRequest.of(page, size))
                .map(participant -> toCycleMemberResponse(cycleId, participant));
    }

    @Override
    public Page<CycleMemberResponse> getCycleMembers(Long groupId, Long cycleId, int page, int size) {
        requireCycleInGroup(groupId, cycleId);
        return participants.findByCycle_IdOrderByPayoutPositionAsc(cycleId, PageRequest.of(page, size))
                .map(participant -> toCycleMemberResponse(cycleId, participant));
    }

    private CycleMemberResponse toCycleMemberResponse(Long cycleId, CycleMembers participant) {
        var member = participant.getGroupMember();
        var user = member.getUser();
        return new CycleMemberResponse(participant.getId(), cycleId, member.getId(),
                user.getId(), user.getFullName(), participant.getPayoutPosition());
    }

    private ContributionPeriods findPeriod(Long groupId, Long periodId) {
        return periods.findByIdAndCycle_Group_Id(periodId, groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Period not found"));
    }

    private void requireCycleInGroup(Long groupId, Long cycleId) {
        if (!cycles.existsByIdAndGroup_Id(cycleId, groupId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cycle not found");
        }
    }

    @Override
    public Page<ContributionPeriodResponse> getCyclePeriods(Long groupId, Long cycleId, int page, int size) {
        requireCycleInGroup(groupId, cycleId);
        return periods.findByCycle_IdOrderByPeriodNumberAsc(cycleId, PageRequest.of(page, size))
                .map(period -> toPeriodResponse(cycleId, period));
    }

    @Override
    public ContributionPeriodResponse getCyclePeriod(Long groupId, Long cycleId, Long periodId) {
        return periods.findByIdAndCycle_IdAndCycle_Group_Id(periodId, cycleId, groupId)
                .map(period -> toPeriodResponse(cycleId, period))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Period not found"));
    }

    @Override
    public Page<ContributionPeriodResponse> getOverduePeriods(Long groupId, int page, int size) {
        if (!groups.existsById(groupId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        LocalDate today = LocalDate.now(ZoneId.of("Africa/Freetown"));
        var pageable = PageRequest.of(page, size, Sort.by("dueDate", "id"));
        return periods.findByCycle_Group_IdAndStatusAndDueDateBefore(groupId, PeriodStatus.PENDING, today, pageable)
                .map(period -> toPeriodResponse(period.getCycle().getId(), period));
    }

    private ContributionPeriodResponse toPeriodResponse(Long cycleId, ContributionPeriods period) {
        var recipient = period.getRecipient().getGroupMember().getUser();
        return new ContributionPeriodResponse(period.getId(), cycleId, period.getPeriodNumber(),
                recipient.getId(), recipient.getFullName(), period.getStartDate(),
                period.getDueDate(), period.getExpectedTotal(), period.getStatus());
    }

    @Override
    public AdminOverviewResponse getOverview() {
        return new AdminOverviewResponse(users.count(), groups.count(), cycles.countByStatus(CycleStatus.ACTIVE));
    }

    @Override
    public Page<UserResponse> getUsers(String search, int page, int size) {
        var pageable = pageRequest(page, size);
        if (search == null || search.isBlank()) {
            return users.findAll(pageable).map(this::toUserResponse);
        }
        String term = search.strip();
        return users.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(term, term, pageable)
                .map(this::toUserResponse);
    }

    @Override
    public UserResponse getUser(Long userId) {
        return users.findById(userId).map(this::toUserResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Override
    public Page<AdminUserMembershipResponse> getUserMemberships(Long userId, int page, int size) {
        requireUser(userId);
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "joinedAt", "id"));
        return members.findByUser_Id(userId, pageable).map(membership -> {
            var group = membership.getGroup();
            return new AdminUserMembershipResponse(membership.getId(), group.getId(), group.getName(),
                    membership.getStatus(), membership.getJoinedAt());
        });
    }

    @Override
    public Page<OsusuGroupResponse> getUserOwnedGroups(Long userId, int page, int size) {
        requireUser(userId);
        return groups.findByMaster_Id(userId, pageRequest(page, size)).map(this::toGroupResponse);
    }

    @Override
    public Page<ContributionResponse> getUserContributions(Long userId, int page, int size) {
        requireUser(userId);
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "paidOn", "id"));
        return contributions.findByCycleMember_GroupMember_User_Id(userId, pageable)
                .map(ContributionResponse::from);
    }

    @Override
    public Page<PayoutResponse> getUserPayouts(Long userId, int page, int size) {
        requireUser(userId);
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "paidOn", "id"));
        return payouts.findByPeriod_Recipient_GroupMember_User_Id(userId, pageable)
                .map(PayoutResponse::from);
    }

    @Override
    public AdminUserSavingsSummary getUserSavingsSummary(Long userId) {
        requireUser(userId);
        return new AdminUserSavingsSummary(userId, "SLE", contributions.sumContributionsForUser(userId),
                payouts.sumPayoutsForRecipient(userId));
    }

    private void requireUser(Long userId) {
        if (!users.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
    }

    @Override
    public Page<OsusuGroupResponse> getGroups(GroupStatus status, int page, int size) {
        var pageable = pageRequest(page, size);
        var results = status == null ? groups.findAll(pageable) : groups.findByStatus(status, pageable);
        return results.map(this::toGroupResponse);
    }

    @Override
    public OsusuGroupResponse getGroup(Long groupId) {
        return groups.findById(groupId).map(this::toGroupResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
    }

    @Override
    public Page<GroupMemberResponse> getGroupMembers(Long groupId, MembershipStatus status, int page, int size) {
        if (!groups.existsById(groupId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "joinedAt", "id"));
        var results = status == null ? members.findByGroup_Id(groupId, pageable)
                : members.findByGroup_IdAndStatus(groupId, status, pageable);
        return results.map(member -> new GroupMemberResponse(member.getId(), groupId,
                member.getUser().getId(), member.getUser().getFullName(), member.getStatus(), member.getJoinedAt()));
    }

    @Override
    public Page<OsusuCycleResponse> getGroupCycles(Long groupId, CycleStatus status, int page, int size) {
        if (!groups.existsById(groupId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "cycleNumber"));
        var results = status == null ? cycles.findByGroup_Id(groupId, pageable)
                : cycles.findByGroup_IdAndStatus(groupId, status, pageable);
        var cycleIds = results.getContent().stream().map(OsusuCycles::getId).toList();
        Map<Long, Long> counts = cycleIds.isEmpty() ? Map.of()
                : participants.countParticipantsByCycleIds(cycleIds).stream().collect(Collectors.toMap(
                        CycleMemberRepository.ParticipantCount::getCycleId, CycleMemberRepository.ParticipantCount::getTotal));
        return results.map(cycle -> toCycleResponse(groupId, cycle, counts.getOrDefault(cycle.getId(), 0L)));
    }

    @Override
    public OsusuCycleResponse getGroupCycle(Long groupId, Long cycleId) {
        var cycle = cycles.findByIdAndGroup_Id(cycleId, groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cycle not found"));
        return toCycleResponse(groupId, cycle, participants.countByCycle_Id(cycleId));
    }

    private OsusuCycleResponse toCycleResponse(Long groupId, OsusuCycles cycle, long participantCount) {
        return new OsusuCycleResponse(cycle.getId(), groupId, cycle.getCycleNumber(),
                cycle.getContributionAmount(), cycle.getCurrency(), cycle.getFrequency(), cycle.getStartDate(),
                cycle.getStatus(), participantCount, cycle.getCreatedAt(), cycle.getCompletedAt());
    }

    private UserResponse toUserResponse(Users user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getPhoneNumber(),
                user.getEmail(), user.getCreatedAt());
    }

    private OsusuGroupResponse toGroupResponse(OsusuGroups group) {
        return new OsusuGroupResponse(group.getId(), group.getName(), group.getDescription(),
                group.getMaster().getId(), group.getContributionAmount(), group.getCurrency(),
                group.getFrequency(), group.getMaxMembers(), group.getStatus(), group.getCreatedAt());
    }

    private PageRequest pageRequest(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }
}
