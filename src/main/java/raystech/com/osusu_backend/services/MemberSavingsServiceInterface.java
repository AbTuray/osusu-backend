package raystech.com.osusu_backend.services;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import raystech.com.osusu_backend.dtos.ContributionResponse;
import raystech.com.osusu_backend.dtos.PayoutResponse;
import raystech.com.osusu_backend.dtos.OsusuCycleResponse;
import raystech.com.osusu_backend.dtos.ContributionPeriodResponse;

public interface MemberSavingsServiceInterface {
    Page<OsusuCycleResponse> getMyCycles(@Min(0) int page, @Min(1) @Max(100) int size);

    Page<ContributionPeriodResponse> getMyCyclePeriods(@NotNull @Positive Long cycleId,
            @Min(0) int page, @Min(1) @Max(100) int size);
    Page<ContributionResponse> getMyContributions(@Min(0) int page, @Min(1) @Max(100) int size);
    Page<PayoutResponse> getMyPayouts(@Min(0) int page, @Min(1) @Max(100) int size);
}
