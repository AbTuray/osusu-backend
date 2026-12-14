package raystech.com.osusu_backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import raystech.com.osusu_backend.models.PaymentMethod;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class RecordPayoutRequest {
    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @Size(max = 100)
    private String paymentReference;

    @NotNull(message = "Payout date is required")
    @PastOrPresent(message = "Payout date cannot be in the future")
    private LocalDate paidOn;
}
