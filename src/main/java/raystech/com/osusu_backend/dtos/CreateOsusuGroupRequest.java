package raystech.com.osusu_backend.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import raystech.com.osusu_backend.models.ContributionFrequency;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CreateOsusuGroupRequest {

    @NotBlank(message = "Group name is required")
    @Size(max = 150, message = "Group name must not exceed 150 characters")
    private String name;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @NotNull(message = "Contribution amount is required")
    @DecimalMin(value = "0.01", message = "Contribution amount must be at least 0.01")
    @Digits(integer = 10, fraction = 2,
            message = "Contribution amount must have at most 10 whole digits and 2 decimal places")
    private BigDecimal contributionAmount;

    @NotNull(message = "Contribution frequency is required")
    private ContributionFrequency frequency;

    @NotNull(message = "Membership limit is required")
    @Min(value = 2, message = "Membership limit must be at least 2")
    private Integer maxMembers;
}
