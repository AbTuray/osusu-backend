package raystech.com.osusu_backend.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import raystech.com.osusu_backend.dtos.CreateOsusuGroupRequest;
import raystech.com.osusu_backend.dtos.OsusuGroupResponse;
import raystech.com.osusu_backend.dtos.UpdateGroupDetailsRequest;

public interface OsusuGroupServiceInterface {

    OsusuGroupResponse updateGroupDetails(@NotNull @Positive Long groupId,
            @NotNull @Valid UpdateGroupDetailsRequest request);

    OsusuGroupResponse createGroup(@NotNull @Valid CreateOsusuGroupRequest request);

    Page<OsusuGroupResponse> getMyGroups(@Min(0) int page, @Min(1) @Max(100) int size);

    OsusuGroupResponse getMyGroup(@NotNull @Positive Long groupId);
}
