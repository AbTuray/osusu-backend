package raystech.com.osusu_backend.services;

import raystech.com.osusu_backend.dtos.AdminUserMembershipResponse;
import raystech.com.osusu_backend.dtos.AdminUserSavingsSummary;

import raystech.com.osusu_backend.dtos.InvitationResponse;
import raystech.com.osusu_backend.models.InvitationStatus;

import raystech.com.osusu_backend.dtos.CycleMemberResponse;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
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

public interface AdminReadServiceInterface {
    Page<ContributionPeriodResponse> getOverduePeriods(@NotNull @Positive Long groupId,
            @Min(0) int page, @Min(1) @Max(100) int size);

    ContributionPeriodResponse getCyclePeriod(@NotNull @Positive Long groupId,
            @NotNull @Positive Long cycleId, @NotNull @Positive Long periodId);

    Page<InvitationResponse> getGroupInvitations(@NotNull @Positive Long groupId,
            InvitationStatus status, @Min(0) int page, @Min(1) @Max(100) int size);

    InvitationResponse getGroupInvitation(@NotNull @Positive Long groupId,
            @NotNull @Positive Long invitationId);

    Page<CycleMemberResponse> getUnpaidParticipants(@NotNull @Positive Long groupId,
            @NotNull @Positive Long periodId, @Min(0) int page, @Min(1) @Max(100) int size);

    Page<AuditLogResponse> getGroupAuditLogs(@NotNull @Positive Long groupId,
            AuditAction action, @Min(0) int page, @Min(1) @Max(100) int size);

    Page<ContributionResponse> getPeriodContributions(@NotNull @Positive Long groupId,
            @NotNull @Positive Long periodId, @Min(0) int page, @Min(1) @Max(100) int size);

    PayoutResponse getPeriodPayout(@NotNull @Positive Long groupId, @NotNull @Positive Long periodId);

    AdminPeriodCollectionResponse getPeriodCollection(@NotNull @Positive Long groupId,
            @NotNull @Positive Long periodId);

    Page<ContributionPeriodResponse> getCyclePeriods(@NotNull @Positive Long groupId,
            @NotNull @Positive Long cycleId, @Min(0) int page, @Min(1) @Max(100) int size);

    Page<CycleMemberResponse> getCycleMembers(@NotNull @Positive Long groupId,
            @NotNull @Positive Long cycleId, @Min(0) int page, @Min(1) @Max(100) int size);

    Page<OsusuCycleResponse> getGroupCycles(@NotNull @Positive Long groupId,
            CycleStatus status, @Min(0) int page, @Min(1) @Max(100) int size);

    AdminOverviewResponse getOverview();

    OsusuCycleResponse getGroupCycle(@NotNull @Positive Long groupId, @NotNull @Positive Long cycleId);

    Page<UserResponse> getUsers(@Size(max = 254) String search, @Min(0) int page, @Min(1) @Max(100) int size);

    UserResponse getUser(@NotNull @Positive Long userId);

    AdminUserSavingsSummary getUserSavingsSummary(@NotNull @Positive Long userId);

    Page<ContributionResponse> getUserContributions(@NotNull @Positive Long userId,
            @Min(0) int page, @Min(1) @Max(100) int size);

    Page<PayoutResponse> getUserPayouts(@NotNull @Positive Long userId,
            @Min(0) int page, @Min(1) @Max(100) int size);

    Page<OsusuGroupResponse> getUserOwnedGroups(@NotNull @Positive Long userId,
            @Min(0) int page, @Min(1) @Max(100) int size);

    Page<AdminUserMembershipResponse> getUserMemberships(@NotNull @Positive Long userId,
            @Min(0) int page, @Min(1) @Max(100) int size);

    Page<OsusuGroupResponse> getGroups(GroupStatus status, @Min(0) int page, @Min(1) @Max(100) int size);

    OsusuGroupResponse getGroup(@NotNull @Positive Long groupId);

    Page<GroupMemberResponse> getGroupMembers(@NotNull @Positive Long groupId,
            MembershipStatus status, @Min(0) int page, @Min(1) @Max(100) int size);
}
