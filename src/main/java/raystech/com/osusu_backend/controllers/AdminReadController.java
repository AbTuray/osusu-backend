package raystech.com.osusu_backend.controllers;

import raystech.com.osusu_backend.dtos.AdminUserMembershipResponse;
import raystech.com.osusu_backend.dtos.AdminUserSavingsSummary;

import raystech.com.osusu_backend.dtos.InvitationResponse;
import raystech.com.osusu_backend.models.InvitationStatus;

import raystech.com.osusu_backend.dtos.CycleMemberResponse;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import raystech.com.osusu_backend.dtos.AdminOverviewResponse;
import raystech.com.osusu_backend.dtos.AuditLogResponse;
import raystech.com.osusu_backend.models.AuditAction;
import raystech.com.osusu_backend.dtos.ContributionResponse;
import raystech.com.osusu_backend.dtos.PayoutResponse;
import raystech.com.osusu_backend.dtos.AdminPeriodCollectionResponse;
import raystech.com.osusu_backend.dtos.ContributionPeriodResponse;
import raystech.com.osusu_backend.dtos.OsusuCycleResponse;
import raystech.com.osusu_backend.models.CycleStatus;
import raystech.com.osusu_backend.dtos.GroupMemberResponse;
import raystech.com.osusu_backend.models.MembershipStatus;
import raystech.com.osusu_backend.dtos.OsusuGroupResponse;
import raystech.com.osusu_backend.dtos.UserResponse;
import raystech.com.osusu_backend.models.GroupStatus;
import raystech.com.osusu_backend.services.AdminReadServiceInterface;

@RestController
@RequestMapping("/api/admin")
public class AdminReadController {
    private final AdminReadServiceInterface adminService;

    public AdminReadController(AdminReadServiceInterface adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/groups/{groupId}/periods/overdue")
    public Page<ContributionPeriodResponse> getOverduePeriods(@PathVariable("groupId") @Positive Long groupId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getOverduePeriods(groupId, page, size);
    }

    @GetMapping("/groups/{groupId}/cycles")
    public Page<OsusuCycleResponse> getGroupCycles(@PathVariable("groupId") @Positive Long groupId,
            @RequestParam(name = "status", required = false) CycleStatus status,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getGroupCycles(groupId, status, page, size);
    }

    @GetMapping("/groups/{groupId}/cycles/{cycleId}")
    public OsusuCycleResponse getGroupCycle(@PathVariable("groupId") @Positive Long groupId,
            @PathVariable("cycleId") @Positive Long cycleId) {
        return adminService.getGroupCycle(groupId, cycleId);
    }

    @GetMapping("/groups/{groupId}/cycles/{cycleId}/periods")
    public Page<ContributionPeriodResponse> getCyclePeriods(
            @PathVariable("groupId") @Positive Long groupId,
            @PathVariable("cycleId") @Positive Long cycleId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getCyclePeriods(groupId, cycleId, page, size);
    }

    @GetMapping("/groups/{groupId}/cycles/{cycleId}/periods/{periodId}")
    public ContributionPeriodResponse getCyclePeriod(@PathVariable("groupId") @Positive Long groupId,
            @PathVariable("cycleId") @Positive Long cycleId,
            @PathVariable("periodId") @Positive Long periodId) {
        return adminService.getCyclePeriod(groupId, cycleId, periodId);
    }

    @GetMapping("/groups/{groupId}/cycles/{cycleId}/members")
    public Page<CycleMemberResponse> getCycleMembers(
            @PathVariable("groupId") @Positive Long groupId,
            @PathVariable("cycleId") @Positive Long cycleId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getCycleMembers(groupId, cycleId, page, size);
    }

    @GetMapping("/overview")
    public AdminOverviewResponse getOverview() {
        return adminService.getOverview();
    }

    @GetMapping("/groups/{groupId}/invitations")
    public Page<InvitationResponse> getGroupInvitations(@PathVariable("groupId") @Positive Long groupId,
            @RequestParam(name = "status", required = false) InvitationStatus status,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getGroupInvitations(groupId, status, page, size);
    }

    @GetMapping("/groups/{groupId}/invitations/{invitationId}")
    public InvitationResponse getGroupInvitation(
            @PathVariable("groupId") @Positive Long groupId,
            @PathVariable("invitationId") @Positive Long invitationId) {
        return adminService.getGroupInvitation(groupId, invitationId);
    }

    @GetMapping("/groups/{groupId}/audit-logs")
    public Page<AuditLogResponse> getGroupAuditLogs(@PathVariable("groupId") @Positive Long groupId,
            @RequestParam(name = "action", required = false) AuditAction action,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getGroupAuditLogs(groupId, action, page, size);
    }

    @GetMapping("/groups/{groupId}/periods/{periodId}/payout")
    public PayoutResponse getPeriodPayout(@PathVariable("groupId") @Positive Long groupId,
            @PathVariable("periodId") @Positive Long periodId) {
        return adminService.getPeriodPayout(groupId, periodId);
    }

    @GetMapping("/groups/{groupId}/periods/{periodId}/contributions")
    public Page<ContributionResponse> getPeriodContributions(
            @PathVariable("groupId") @Positive Long groupId,
            @PathVariable("periodId") @Positive Long periodId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getPeriodContributions(groupId, periodId, page, size);
    }

    @GetMapping("/groups/{groupId}/periods/{periodId}/contributions/unpaid")
    public Page<CycleMemberResponse> getUnpaidParticipants(
            @PathVariable("groupId") @Positive Long groupId,
            @PathVariable("periodId") @Positive Long periodId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getUnpaidParticipants(groupId, periodId, page, size);
    }

    @GetMapping("/groups/{groupId}/periods/{periodId}/contributions/summary")
    public AdminPeriodCollectionResponse getPeriodCollection(@PathVariable("groupId") @Positive Long groupId,
            @PathVariable("periodId") @Positive Long periodId) {
        return adminService.getPeriodCollection(groupId, periodId);
    }

    @GetMapping("/users")
    public Page<UserResponse> getUsers(
            @RequestParam(name = "search", required = false) @Size(max = 254) String search,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getUsers(search, page, size);
    }

    @GetMapping("/groups")
    public Page<OsusuGroupResponse> getGroups(
            @RequestParam(name = "status", required = false) GroupStatus status,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getGroups(status, page, size);
    }

    @GetMapping("/users/{userId}")
    public UserResponse getUser(@PathVariable("userId") @Positive Long userId) {
        return adminService.getUser(userId);
    }

    @GetMapping("/users/{userId}/contributions")
    public Page<ContributionResponse> getUserContributions(@PathVariable("userId") @Positive Long userId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getUserContributions(userId, page, size);
    }

    @GetMapping("/users/{userId}/savings-summary")
    public AdminUserSavingsSummary getUserSavingsSummary(@PathVariable("userId") @Positive Long userId) {
        return adminService.getUserSavingsSummary(userId);
    }

    @GetMapping("/users/{userId}/payouts")
    public Page<PayoutResponse> getUserPayouts(@PathVariable("userId") @Positive Long userId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getUserPayouts(userId, page, size);
    }

    @GetMapping("/users/{userId}/owned-groups")
    public Page<OsusuGroupResponse> getUserOwnedGroups(@PathVariable("userId") @Positive Long userId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getUserOwnedGroups(userId, page, size);
    }

    @GetMapping("/users/{userId}/memberships")
    public Page<AdminUserMembershipResponse> getUserMemberships(@PathVariable("userId") @Positive Long userId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getUserMemberships(userId, page, size);
    }

    @GetMapping("/groups/{groupId}")
    public OsusuGroupResponse getGroup(@PathVariable("groupId") @Positive Long groupId) {
        return adminService.getGroup(groupId);
    }

    @GetMapping("/groups/{groupId}/members")
    public Page<GroupMemberResponse> getGroupMembers(@PathVariable("groupId") @Positive Long groupId,
            @RequestParam(name = "status", required = false) MembershipStatus status,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminService.getGroupMembers(groupId, status, page, size);
    }
}
