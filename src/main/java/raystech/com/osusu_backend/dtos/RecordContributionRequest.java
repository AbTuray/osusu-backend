package raystech.com.osusu_backend.dtos;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import raystech.com.osusu_backend.models.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class RecordContributionRequest {
    @NotNull(message = "Cycle participant ID is required")
    @Positive
    private Long cycleMemberId;

    @NotNull(message = "Amount is required")
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal amount;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @Size(max = 100)
    private String paymentReference;

    @NotNull(message = "Payment date is required")
    @PastOrPresent(message = "Payment date cannot be in the future")
    private LocalDate paidOn;
}
