package raystech.com.osusu_backend.services;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import raystech.com.osusu_backend.dtos.GroupMemberResponse;
import raystech.com.osusu_backend.dtos.OsusuGroupResponse;

public interface GroupMemberServiceInterface {

    Page<OsusuGroupResponse> getMyJoinedGroups(@Min(0) int page, @Min(1) @Max(100) int size);

    Page<GroupMemberResponse> getActiveMembers(
            @NotNull @Positive Long groupId,
            @Min(0) int page,
            @Min(1) @Max(100) int size);
}
