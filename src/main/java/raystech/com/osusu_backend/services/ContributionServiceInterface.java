package raystech.com.osusu_backend.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import raystech.com.osusu_backend.dtos.ContributionResponse;
import raystech.com.osusu_backend.dtos.RecordContributionRequest;
import raystech.com.osusu_backend.dtos.PeriodCollectionSummary;
import raystech.com.osusu_backend.dtos.CycleMemberResponse;

public interface ContributionServiceInterface {
    PeriodCollectionSummary getCollectionSummary(@NotNull @Positive Long groupId,
            @NotNull @Positive Long periodId);

    Page<CycleMemberResponse> getUnpaidParticipants(@NotNull @Positive Long groupId,
            @NotNull @Positive Long periodId, @Min(0) int page, @Min(1) @Max(100) int size);

    ContributionResponse recordContribution(@NotNull @Positive Long groupId,
            @NotNull @Positive Long periodId, @NotNull @Valid RecordContributionRequest request);

    Page<ContributionResponse> getContributions(@NotNull @Positive Long groupId,
            @NotNull @Positive Long periodId, @Min(0) int page, @Min(1) @Max(100) int size);
}
