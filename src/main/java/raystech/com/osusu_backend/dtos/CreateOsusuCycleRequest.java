package raystech.com.osusu_backend.dtos;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CreateOsusuCycleRequest {

    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be today or later")
    private LocalDate startDate;

    // Membership IDs, in order: the first ID receives payout position 1.
    @NotNull(message = "Payout order is required")
    @Size(min = 2, message = "A cycle requires at least two participants")
    private List<@NotNull @Positive Long> memberIdsInPayoutOrder;

    @AssertTrue(message = "Payout order must not contain duplicate membership IDs")
    public boolean isPayoutOrderUnique() {
        return memberIdsInPayoutOrder == null
                || new HashSet<>(memberIdsInPayoutOrder).size() == memberIdsInPayoutOrder.size();
    }
}
