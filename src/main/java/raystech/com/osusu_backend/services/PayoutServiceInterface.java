package raystech.com.osusu_backend.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import raystech.com.osusu_backend.dtos.PayoutResponse;
import raystech.com.osusu_backend.dtos.RecordPayoutRequest;

public interface PayoutServiceInterface {
    PayoutResponse recordPayout(@NotNull @Positive Long groupId,
            @NotNull @Positive Long periodId, @NotNull @Valid RecordPayoutRequest request);

    PayoutResponse getPayout(@NotNull @Positive Long groupId, @NotNull @Positive Long periodId);
}
