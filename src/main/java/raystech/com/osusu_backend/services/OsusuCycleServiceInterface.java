package raystech.com.osusu_backend.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import raystech.com.osusu_backend.dtos.*;

public interface OsusuCycleServiceInterface {
    OsusuCycleResponse cancelDraftCycle(@NotNull @Positive Long groupId, @NotNull @Positive Long cycleId);

    OsusuCycleResponse startCycle(@NotNull @Positive Long groupId, @NotNull @Positive Long cycleId);

    Page<ContributionPeriodResponse> getPeriods(@NotNull @Positive Long groupId,
            @NotNull @Positive Long cycleId, @Min(0) int page, @Min(1) @Max(100) int size);
    OsusuCycleResponse createCycle(@NotNull @Positive Long groupId,
                                   @NotNull @Valid CreateOsusuCycleRequest request);

    Page<OsusuCycleResponse> getCycles(@NotNull @Positive Long groupId,
                                      @Min(0) int page, @Min(1) @Max(100) int size);

    OsusuCycleResponse getCycle(@NotNull @Positive Long groupId, @NotNull @Positive Long cycleId);

    Page<CycleMemberResponse> getCycleMembers(@NotNull @Positive Long groupId,
                                             @NotNull @Positive Long cycleId,
                                             @Min(0) int page, @Min(1) @Max(100) int size);
}
